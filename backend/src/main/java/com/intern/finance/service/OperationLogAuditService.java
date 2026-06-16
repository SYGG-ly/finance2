package com.intern.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intern.finance.common.BusinessException;
import com.intern.finance.config.DeepSeekProperties;
import com.intern.finance.entity.SysOperationLog;
import com.intern.finance.mapper.SysOperationLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OperationLogAuditService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final SysOperationLogMapper operationLogMapper;
    private final DeepSeekProperties deepSeekProperties;
    private final ObjectMapper objectMapper;

    public void streamRecentAudit(OutputStream outputStream) throws IOException {
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8));
        List<SysOperationLog> logs = List.of();
        try {
            logs = loadRecentLogs();
            if (logs.isEmpty()) {
                sendEvent(writer, "message", "最近 7 天暂无可审计日志。");
                sendEvent(writer, "done", "[DONE]");
                return;
            }

            if (deepSeekProperties.getApiKey() == null || deepSeekProperties.getApiKey().isBlank()) {
                sendEvent(writer, "message", buildLocalAudit(logs, "未配置 DeepSeek API Key，已使用本地规则生成审计结论。"));
                sendEvent(writer, "done", "[DONE]");
                return;
            }

            boolean hasAiContent = streamFromDeepSeek(buildPrompt(logs), writer);
            if (!hasAiContent) {
                sendEvent(writer, "message", buildLocalAudit(logs, "DeepSeek 暂无返回内容，已使用本地规则生成审计结论。"));
            }
            sendEvent(writer, "done", "[DONE]");
        } catch (IOException ex) {
            log.info("Audit stream connection closed by client: {}", ex.getMessage());
        } catch (BusinessException ex) {
            sendEvent(writer, "message", buildLocalAudit(logs, ex.getMessage() + " 已使用本地规则生成审计结论。"));
            sendEvent(writer, "done", "[DONE]");
        } catch (Exception ex) {
            log.error("AI audit stream failed", ex);
            sendEvent(writer, "message", buildLocalAudit(logs, "AI 日志审计暂时不可用，已使用本地规则生成审计结论。"));
            sendEvent(writer, "done", "[DONE]");
        } finally {
            writer.flush();
        }
    }

    private List<SysOperationLog> loadRecentLogs() {
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusDays(7);
        return operationLogMapper.selectList(new LambdaQueryWrapper<SysOperationLog>()
            .ge(SysOperationLog::getOperationTime, startTime)
            .le(SysOperationLog::getOperationTime, endTime)
            .orderByDesc(SysOperationLog::getOperationTime)
            .orderByDesc(SysOperationLog::getId));
    }

    private String buildPrompt(List<SysOperationLog> logs) {
        long total = logs.size();
        long successCount = logs.stream().filter(log -> Integer.valueOf(1).equals(log.getResultStatus())).count();
        long failCount = total - successCount;
        long deleteCount = logs.stream().filter(this::isDeleteAction).count();
        long permissionChangeCount = logs.stream().filter(this::isPermissionAction).count();

        Map<String, Long> operatorTop = topN(logs.stream()
            .collect(Collectors.groupingBy(log -> safeText(log.getOperatorName()), Collectors.counting())), 3);
        Map<String, Long> moduleTop = topN(logs.stream()
            .collect(Collectors.groupingBy(log -> safeText(log.getModuleName()), Collectors.counting())), 3);

        String latestTime = logs.stream()
            .map(SysOperationLog::getOperationTime)
            .filter(time -> time != null)
            .max(LocalDateTime::compareTo)
            .map(TIME_FORMATTER::format)
            .orElse("-");

        return String.join("\n",
            "你是后台系统的日志审计助手。",
            "请基于以下最近 7 天日志统计，用中文输出完整的审计分析。",
            "要求：",
            "1. 不要标题，可以分段输出，不要 Markdown。",
            "2. 围绕日志事实展开，不要空话，不要编造问题。",
            "3. 重点分析总体情况、高频操作用户、删除行为、权限相关变更、失败操作、潜在风险。",
            "4. 没有明显异常的部分直接说明无明显异常。",
            "",
            "统计信息：",
            "总操作数: " + total,
            "成功数: " + successCount,
            "失败数: " + failCount,
            "删除相关操作数: " + deleteCount,
            "权限/角色/菜单变更数: " + permissionChangeCount,
            "高频操作用户 TOP3: " + joinStats(operatorTop),
            "高频模块 TOP3: " + joinStats(moduleTop),
            "最近一条日志时间: " + latestTime);
    }

    private boolean streamFromDeepSeek(String prompt, BufferedWriter writer) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(deepSeekProperties.getBaseUrl()).toURL().openConnection();
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setConnectTimeout(deepSeekProperties.getConnectTimeoutMs());
        connection.setReadTimeout(deepSeekProperties.getReadTimeoutMs());
        connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        connection.setRequestProperty("Accept", "text/event-stream");
        connection.setRequestProperty("Authorization", "Bearer " + deepSeekProperties.getApiKey());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", deepSeekProperties.getModel());
        payload.put("stream", true);
        payload.put("messages", List.of(
            Map.of("role", "system", "content", "你是一个谨慎、客观的系统日志审计助手。"),
            Map.of("role", "user", "content", prompt)
        ));

        try (OutputStream connectionOutput = connection.getOutputStream()) {
            connectionOutput.write(objectMapper.writeValueAsBytes(payload));
            connectionOutput.flush();
        }

        int statusCode = connection.getResponseCode();
        InputStream responseStream = statusCode >= 200 && statusCode < 300
            ? connection.getInputStream()
            : connection.getErrorStream();

        if (statusCode < 200 || statusCode >= 300) {
            String errorBody = readBody(responseStream);
            log.error("DeepSeek API failed, status={}, body={}", statusCode, errorBody);
            if (statusCode == 401 || statusCode == 403) {
                throw new BusinessException("DeepSeek API Key 无效或已失效，请更新后重试。");
            }
            throw new BusinessException("DeepSeek 审计调用失败。");
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(responseStream, StandardCharsets.UTF_8))) {
            String line;
            boolean hasContent = false;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("data:")) {
                    continue;
                }
                String data = line.substring(5).trim();
                if (data.isBlank() || "[DONE]".equals(data)) {
                    continue;
                }
                JsonNode root = objectMapper.readTree(data);
                JsonNode contentNode = root.path("choices").path(0).path("delta").path("content");
                if (!contentNode.isMissingNode() && !contentNode.isNull()) {
                    String content = contentNode.asText();
                    if (!content.isBlank()) {
                        hasContent = true;
                        sendEvent(writer, "message", content);
                    }
                }
            }
            return hasContent;
        } finally {
            connection.disconnect();
        }
    }

    private String buildLocalAudit(List<SysOperationLog> logs, String reason) {
        if (logs == null || logs.isEmpty()) {
            return reason + " 最近 7 天暂无可审计日志。";
        }

        long total = logs.size();
        long successCount = logs.stream().filter(log -> Integer.valueOf(1).equals(log.getResultStatus())).count();
        long failCount = total - successCount;
        long deleteCount = logs.stream().filter(this::isDeleteAction).count();
        long permissionChangeCount = logs.stream().filter(this::isPermissionAction).count();

        Map<String, Long> operatorTop = topN(logs.stream()
            .collect(Collectors.groupingBy(log -> safeText(log.getOperatorName()), Collectors.counting())), 3);
        Map<String, Long> moduleTop = topN(logs.stream()
            .collect(Collectors.groupingBy(log -> safeText(log.getModuleName()), Collectors.counting())), 3);

        String latestTime = logs.stream()
            .map(SysOperationLog::getOperationTime)
            .filter(time -> time != null)
            .max(LocalDateTime::compareTo)
            .map(TIME_FORMATTER::format)
            .orElse("-");

        String risk = failCount > 0 || deleteCount > 0 || permissionChangeCount > 0
            ? "需要重点关注失败操作、删除操作以及权限相关变更，建议结合操作人和具体请求参数进一步复核。"
            : "本周期日志以正常业务操作为主，未发现明显高风险操作。";

        return reason
            + " 最近 7 天共记录 " + total + " 条操作日志，成功 " + successCount + " 条，失败 " + failCount + " 条。"
            + " 删除相关操作 " + deleteCount + " 条，权限/角色/菜单相关变更 " + permissionChangeCount + " 条。"
            + " 高频操作用户 TOP3：" + joinStats(operatorTop) + "。"
            + " 高频模块 TOP3：" + joinStats(moduleTop) + "。"
            + " 最近一条日志时间：" + latestTime + "。"
            + risk;
    }

    private void sendEvent(BufferedWriter writer, String event, String data) throws IOException {
        writer.write("event: " + event + "\n");
        writer.write("data: " + data.replace("\r", "").replace("\n", " ") + "\n\n");
        writer.flush();
    }

    private String readBody(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return "";
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }

    private boolean isDeleteAction(SysOperationLog log) {
        String text = String.join(" ",
            safeText(log.getOperationType()),
            safeText(log.getRequestUri()),
            safeText(log.getRequestParam()));
        String normalized = text.toLowerCase();
        return normalized.contains("delete")
            || normalized.contains("remove")
            || text.contains("删除");
    }

    private boolean isPermissionAction(SysOperationLog log) {
        String text = String.join(" ",
            safeText(log.getModuleName()),
            safeText(log.getOperationType()),
            safeText(log.getRequestUri()),
            safeText(log.getRequestParam()));
        String normalized = text.toLowerCase();
        return normalized.contains("role")
            || normalized.contains("menu")
            || normalized.contains("permission")
            || normalized.contains("auth")
            || text.contains("角色")
            || text.contains("菜单")
            || text.contains("权限");
    }

    private Map<String, Long> topN(Map<String, Long> source, int size) {
        return source.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
            .limit(size)
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (a, b) -> a,
                LinkedHashMap::new
            ));
    }

    private String joinStats(Map<String, Long> stats) {
        if (stats.isEmpty()) {
            return "-";
        }
        return stats.entrySet().stream()
            .map(entry -> entry.getKey() + ":" + entry.getValue())
            .collect(Collectors.joining("，"));
    }

    private String safeText(String text) {
        return text == null || text.isBlank() ? "-" : text;
    }
}
