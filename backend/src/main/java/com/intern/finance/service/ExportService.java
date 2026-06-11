package com.intern.finance.service;

import com.intern.finance.dto.RecordQueryRequest;
import com.intern.finance.vo.FinanceRecordVO;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExportService {

    private final RecordService recordService;
    private final PermissionService permissionService;
    private final OperationLogService operationLogService;

    public void exportRecords(RecordQueryRequest request, HttpServletResponse response) {
        permissionService.requirePermission("record:export");
        try {
            request.setPageNum(1);
            request.setPageSize(10000);
            List<FinanceRecordVO> records = recordService.page(request).getList();
            String fileName = URLEncoder.encode("收支记录导出.csv", StandardCharsets.UTF_8);
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);
            try (ServletOutputStream outputStream = response.getOutputStream()) {
                outputStream.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
                outputStream.write("收支类型,分类,金额,收支日期,备注,创建人,创建时间\n".getBytes(StandardCharsets.UTF_8));
                for (FinanceRecordVO record : records) {
                    String type = "INCOME".equals(record.getRecordType()) ? "收入" : "支出";
                    String line = String.join(",",
                        csv(type),
                        csv(record.getCategoryName()),
                        csv(String.valueOf(record.getAmount())),
                        csv(String.valueOf(record.getBusinessDate())),
                        csv(record.getRemark()),
                        csv(record.getCreatorName()),
                        csv(String.valueOf(record.getCreatedAt()))
                    ) + "\n";
                    outputStream.write(line.getBytes(StandardCharsets.UTF_8));
                }
                outputStream.flush();
            }
            operationLogService.log("收支记录", "导出", "/api/finance/export/records", "GET", String.valueOf(request), 1);
        } catch (Exception e) {
            throw new RuntimeException("导出失败", e);
        }
    }

    private String csv(String value) {
        if (value == null) {
            return "\"\"";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
