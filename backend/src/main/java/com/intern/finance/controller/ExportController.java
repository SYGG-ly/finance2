package com.intern.finance.controller;

import com.intern.finance.dto.RecordQueryRequest;
import com.intern.finance.service.ExportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finance/export")
@RequiredArgsConstructor
public class ExportController {

    private final ExportService exportService;

    @GetMapping("/records")
    public void exportRecords(RecordQueryRequest request, HttpServletResponse response) {
        exportService.exportRecords(request, response);
    }
}
