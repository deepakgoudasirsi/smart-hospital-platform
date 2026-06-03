package com.smarthospital.analytics.service;

import com.smarthospital.analytics.dto.DashboardSummary;
import com.smarthospital.common.export.CsvExportService;
import com.smarthospital.common.serialization.ReportSnapshot;
import com.smarthospital.common.serialization.SnapshotFileService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
@Service
public class AnalyticsService {

    private static final String PREFIX = "analytics:";
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    private final StringRedisTemplate redis;
    private final CsvExportService csvExportService;
    private final SnapshotFileService snapshotFileService;

    public AnalyticsService(
            StringRedisTemplate redis,
            CsvExportService csvExportService,
            SnapshotFileService snapshotFileService) {
        this.redis = redis;
        this.csvExportService = csvExportService;
        this.snapshotFileService = snapshotFileService;
    }

    public void recordAppointment(String type, Long doctorId, String status) {
        String today = LocalDate.now().toString();
        redis.opsForValue().increment(PREFIX + "appointments:" + today);
        redis.opsForValue().increment(PREFIX + "appointments:" + status + ":" + today);
        redis.opsForValue().increment(PREFIX + "type:" + type + ":" + today);
        if (doctorId != null && doctorId > 0) {
            redis.opsForValue().increment(PREFIX + "doctor:" + doctorId + ":" + today);
            redis.opsForSet().add(PREFIX + "doctors:active", String.valueOf(doctorId));
        }
    }

    public void recordPatientRegistered() {
        redis.opsForValue().increment(PREFIX + "patients:total");
    }

    public void recordPayment(BigDecimal amount) {
        String today = LocalDate.now().toString();
        String month = today.substring(0, 7);
        redis.opsForValue().increment(PREFIX + "revenue:" + today, amount.doubleValue());
        redis.opsForValue().increment(PREFIX + "revenue:month:" + month, amount.doubleValue());
    }

    public DashboardSummary getDashboard() {
        String today = LocalDate.now().toString();
        String month = today.substring(0, 7);

        long appointmentsToday = getLong(PREFIX + "appointments:" + today);
        long completed = getLong(PREFIX + "appointments:COMPLETED:" + today);
        long cancelled = getLong(PREFIX + "appointments:CANCELLED:" + today);
        long patients = getLong(PREFIX + "patients:total");
        BigDecimal revenueToday = BigDecimal.valueOf(getDouble(PREFIX + "revenue:" + today));
        BigDecimal revenueMonth = BigDecimal.valueOf(getDouble(PREFIX + "revenue:month:" + month));

        Map<Long, Long> doctorUtil = getDoctorUtilization(today);

        Map<String, Long> byType = Map.of(
                "IN_PERSON", getLong(PREFIX + "type:IN_PERSON:" + today),
                "TELEMEDICINE", getLong(PREFIX + "type:TELEMEDICINE:" + today)
        );

        return new DashboardSummary(
                appointmentsToday, completed, cancelled, patients,
                revenueToday, revenueMonth, doctorUtil, byType);
    }

    public Map<String, Long> getDailyAppointments() {
        String today = LocalDate.now().toString();
        return Map.of(
                "total", getLong(PREFIX + "appointments:" + today),
                "completed", getLong(PREFIX + "appointments:COMPLETED:" + today),
                "cancelled", getLong(PREFIX + "appointments:CANCELLED:" + today),
                "scheduled", getLong(PREFIX + "appointments:SCHEDULED:" + today)
        );
    }

    public Map<String, BigDecimal> getRevenueAnalysis() {
        String today = LocalDate.now().toString();
        String month = today.substring(0, 7);
        return Map.of(
                "today", BigDecimal.valueOf(getDouble(PREFIX + "revenue:" + today)),
                "thisMonth", BigDecimal.valueOf(getDouble(PREFIX + "revenue:month:" + month))
        );
    }

    public Map<Long, Long> getDoctorUtilizationReport() {
        return getDoctorUtilization(LocalDate.now().toString());
    }

    public Map<String, Long> getPatientStatistics() {
        return Map.of("totalRegistered", getLong(PREFIX + "patients:total"));
    }

    public CompletableFuture<Path> exportDashboardCsvAsync(Path outputDir) {
        return CompletableFuture.supplyAsync(() -> {
            DashboardSummary d = getDashboard();
            try {
                List<String> headers = List.of("metric", "value");
                List<List<String>> rows = List.of(
                        List.of("appointmentsToday", String.valueOf(d.totalAppointmentsToday())),
                        List.of("completedToday", String.valueOf(d.completedAppointmentsToday())),
                        List.of("revenueToday", d.revenueToday().toPlainString()),
                        List.of("totalPatients", String.valueOf(d.totalPatients()))
                );
                return csvExportService.writeCsvFile(outputDir.resolve("dashboard-" + LocalDate.now() + ".csv"), headers, rows);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public Path saveDashboardSnapshot(Path directory) throws IOException {
        DashboardSummary d = getDashboard();
        ReportSnapshot snapshot = new ReportSnapshot(
                UUID.randomUUID().toString(),
                "DASHBOARD",
                Instant.now(),
                Map.of(
                        "appointmentsToday", d.totalAppointmentsToday(),
                        "revenueToday", d.revenueToday(),
                        "patients", d.totalPatients()
                )
        );
        return snapshotFileService.saveSnapshot(snapshot, directory);
    }

    private Map<Long, Long> getDoctorUtilization(String today) {
        Set<String> doctorIds = redis.opsForSet().members(PREFIX + "doctors:active");
        if (doctorIds == null || doctorIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, Long> util = new HashMap<>();
        for (String doctorId : doctorIds) {
            long count = getLong(PREFIX + "doctor:" + doctorId + ":" + today);
            if (count > 0) {
                util.put(Long.parseLong(doctorId), count);
            }
        }
        return util;
    }

    private long getLong(String key) {
        String val = redis.opsForValue().get(key);
        return val != null ? Long.parseLong(val) : 0L;
    }

    private double getDouble(String key) {
        String val = redis.opsForValue().get(key);
        return val != null ? Double.parseDouble(val) : 0.0;
    }
}
