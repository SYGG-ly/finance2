package com.intern.finance.service;

import com.intern.finance.dto.RecordQueryRequest;
import com.intern.finance.vo.FinanceRecordVO;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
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
            String fileName = URLEncoder.encode("收支记录导出.xlsx", StandardCharsets.UTF_8);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);

            try (Workbook workbook = new XSSFWorkbook(); ServletOutputStream outputStream = response.getOutputStream()) {
                Sheet sheet = workbook.createSheet("收支记录");
                sheet.setDefaultColumnWidth(18);

                CellStyle headerStyle = workbook.createCellStyle();
                headerStyle.setAlignment(HorizontalAlignment.CENTER);
                headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

                String[] headers = {"收支类型", "分类", "金额", "收支日期", "备注", "创建人", "创建时间"};
                Row headerRow = sheet.createRow(0);
                for (int i = 0; i < headers.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(headers[i]);
                    cell.setCellStyle(headerStyle);
                }

                for (int i = 0; i < records.size(); i++) {
                    FinanceRecordVO record = records.get(i);
                    Row row = sheet.createRow(i + 1);
                    row.createCell(0).setCellValue("INCOME".equals(record.getRecordType()) ? "收入" : "支出");
                    row.createCell(1).setCellValue(defaultString(record.getCategoryName()));
                    row.createCell(2).setCellValue(record.getAmount() == null ? 0D : record.getAmount().doubleValue());
                    row.createCell(3).setCellValue(String.valueOf(record.getBusinessDate()));
                    row.createCell(4).setCellValue(defaultString(record.getRemark()));
                    row.createCell(5).setCellValue(defaultString(record.getCreatorName()));
                    row.createCell(6).setCellValue(String.valueOf(record.getCreatedAt()));
                }

                workbook.write(outputStream);
                outputStream.flush();
            }

            operationLogService.log("收支记录", "导出", "/api/finance/export/records", "GET", String.valueOf(request), 1);
        } catch (Exception e) {
            throw new RuntimeException("导出失败", e);
        }
    }

    private String defaultString(String value) {
        return value == null ? "" : value;
    }
}
