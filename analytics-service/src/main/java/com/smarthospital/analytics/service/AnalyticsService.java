package com.smarthospital.analytics.service;

import com.smarthospital.analytics.dto.DashboardSummary;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class AnalyticsService {

    private static final String PREFIX = "analytics:";

    private final StringRedisTemplate redis;
    private final AtomicLong patientCounter = new AtomicLong(0);
    private final Map<Long, AtomicLong> doctorAppointments = new HashMap<>();

    public AnalyticsService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public void recordAppointment(String type, Long doctorId, String status) {
        String today = LocalDate.now().toString();
        redis.opsForValue().increment(PREFIX + "appointments:" + today);
        redis.opsForValue().increment(PREFIX + "appointments:" + status + ":" + today);
        redis.opsForValue().increment(PREFIX + "type:" + type + ":" + today);

        doctorAppointments.computeIfAbsent(doctorId, k -> new AtomicLong(0)).incrementAndGet();
        redis.opsForValue().increment(PREFIX + "doctor:" + doctorId + ":" + today);
    }

    public void recordPatientRegistered() {
        patientCounter.incrementAndGet();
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

        Map<Long, Long> doctorUtil = new HashMap<>();
        doctorAppointments.forEach((id, count) -> doctorUtil.put(id, count.get()));

        Map<String, Long> byType = Map.of(
                "IN_PERSON", getLong(PREFIX + "type:IN_PERSON:" + today),
                "TELEMEDICINE", getLong(PREFIX + "type:TELEMEDICINE:" + today)
        );

        return new DashboardSummary(
                appointmentsToday, completed, cancelled, patients,
                revenueToday, revenueMonth, doctorUtil, byType);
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
