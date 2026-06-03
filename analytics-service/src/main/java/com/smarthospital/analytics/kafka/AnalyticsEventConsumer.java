package com.smarthospital.analytics.kafka;

import com.smarthospital.analytics.service.AnalyticsService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.Map;

@Component
@org.springframework.context.annotation.Profile("!local")
public class AnalyticsEventConsumer {

    private final AnalyticsService analyticsService;

    public AnalyticsEventConsumer(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @KafkaListener(topics = "hospital.appointment.events", groupId = "analytics-service")
    public void onAppointment(Map<String, Object> event) {
        Long doctorId = event.get("doctorId") != null ? ((Number) event.get("doctorId")).longValue() : 0L;
        String type = String.valueOf(event.getOrDefault("type", "IN_PERSON"));
        String status = event.get("event").toString().contains("cancelled") ? "CANCELLED" : "SCHEDULED";
        if ("appointment.booked".equals(event.get("event"))) {
            analyticsService.recordAppointment(type, doctorId, "SCHEDULED");
        }
    }

    @KafkaListener(topics = "hospital.patient.events", groupId = "analytics-service")
    public void onPatient(Map<String, Object> event) {
        if ("patient.registered".equals(String.valueOf(event.get("event")))) {
            analyticsService.recordPatientRegistered();
        }
    }

    @KafkaListener(topics = "hospital.billing.events", groupId = "analytics-service")
    public void onBilling(Map<String, Object> event) {
        if ("payment.completed".equals(String.valueOf(event.get("event")))) {
            Object amount = event.get("amount");
            if (amount != null) {
                analyticsService.recordPayment(new BigDecimal(amount.toString()));
            }
        }
    }
}
