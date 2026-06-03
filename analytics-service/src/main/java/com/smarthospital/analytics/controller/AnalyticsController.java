package com.smarthospital.analytics.controller;

import com.smarthospital.analytics.dto.DashboardSummary;
import com.smarthospital.analytics.service.AnalyticsService;
import com.smarthospital.common.dto.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<DashboardSummary> getDashboard() {
        return ApiResponse.ok(analyticsService.getDashboard());
    }
}
