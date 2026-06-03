package com.smarthospital.analytics.dto;

import java.math.BigDecimal;
import java.util.Map;

public record DashboardSummary(
        long totalAppointmentsToday,
        long completedAppointmentsToday,
        long cancelledAppointmentsToday,
        long totalPatients,
        BigDecimal revenueToday,
        BigDecimal revenueThisMonth,
        Map<Long, Long> doctorUtilization,
        Map<String, Long> appointmentsByType
) {}
