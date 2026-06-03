package com.smarthospital.analytics.controller;

import com.smarthospital.analytics.dto.DashboardSummary;
import com.smarthospital.analytics.service.AnalyticsService;
import com.smarthospital.common.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @Value("${analytics.export-dir:./exports}")
    private String exportDir;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<DashboardSummary> getDashboard() {
        return ApiResponse.ok(analyticsService.getDashboard());
    }

    @GetMapping("/appointments/daily")
    public ApiResponse<Map<String, Long>> getDailyAppointments() {
        return ApiResponse.ok(analyticsService.getDailyAppointments());
    }

    @GetMapping("/revenue")
    public ApiResponse<Map<String, BigDecimal>> getRevenue() {
        return ApiResponse.ok(analyticsService.getRevenueAnalysis());
    }

    @GetMapping("/doctors/utilization")
    public ApiResponse<Map<Long, Long>> getDoctorUtilization() {
        return ApiResponse.ok(analyticsService.getDoctorUtilizationReport());
    }

    @GetMapping("/patients/stats")
    public ApiResponse<Map<String, Long>> getPatientStats() {
        return ApiResponse.ok(analyticsService.getPatientStatistics());
    }

    @GetMapping("/export/csv")
    public ResponseEntity<Resource> exportCsv() throws Exception {
        Path file = analyticsService.exportDashboardCsvAsync(Path.of(exportDir)).join();
        Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getFileName())
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(resource);
    }
}
