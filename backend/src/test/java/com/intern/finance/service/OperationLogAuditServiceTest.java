package com.intern.finance.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intern.finance.config.DeepSeekProperties;
import com.intern.finance.entity.SysOperationLog;
import com.intern.finance.mapper.SysOperationLogMapper;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OperationLogAuditServiceTest {

    @Test
    void streamRecentAuditReturnsMessageAndDoneWhenNoRecentLogs() throws Exception {
        SysOperationLogMapper mapper = mock(SysOperationLogMapper.class);
        when(mapper.selectList(any(Wrapper.class))).thenReturn(Collections.<SysOperationLog>emptyList());

        OperationLogAuditService service = new OperationLogAuditService(
            mapper,
            new DeepSeekProperties(),
            new ObjectMapper()
        );

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        service.streamRecentAudit(outputStream);

        String output = outputStream.toString(StandardCharsets.UTF_8);
        assertThat(output).contains("event: message");
        assertThat(output).contains("最近 7 天暂无可审计日志。");
        assertThat(output).contains("event: done");
        assertThat(output).contains("data: [DONE]");
    }

    @Test
    void streamRecentAuditReturnsLocalAuditWhenApiKeyIsMissing() throws Exception {
        SysOperationLog log = new SysOperationLog();
        log.setModuleName("记账管理");
        log.setOperationType("新增");
        log.setOperatorName("admin");
        log.setRequestUri("/api/finance/records");
        log.setResultStatus(1);
        log.setOperationTime(LocalDateTime.now());

        SysOperationLogMapper mapper = mock(SysOperationLogMapper.class);
        when(mapper.selectList(any(Wrapper.class))).thenReturn(List.of(log));

        DeepSeekProperties properties = new DeepSeekProperties();
        properties.setApiKey("");
        OperationLogAuditService service = new OperationLogAuditService(
            mapper,
            properties,
            new ObjectMapper()
        );

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        service.streamRecentAudit(outputStream);

        String output = outputStream.toString(StandardCharsets.UTF_8);
        assertThat(output).contains("event: message");
        assertThat(output).contains("未配置 DeepSeek API Key");
        assertThat(output).contains("已使用本地规则生成审计结论");
        assertThat(output).contains("最近 7 天共记录");
        assertThat(output).contains("event: done");
    }
}
