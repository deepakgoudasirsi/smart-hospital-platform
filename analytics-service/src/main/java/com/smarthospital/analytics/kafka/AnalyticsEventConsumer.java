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
        String eventType = String.valueOf(event.get("event"));
        Long doctorId = event.get("doctorId") != null ? ((Number) event.get("doctorId")).longValue() : 0L;
        String type = String.valueOf(event.getOrDefault("type", "IN_PERSON"));

        switch (eventType) {
            case "appointment.booked" -> analyticsService.recordAppointment(type, doctorId, "SCHEDULED");
            case "appointment.cancelled" -> analyticsService.recordAppointment(type, doctorId, "CANCELLED");
            case "prescription.issued", "appointment.completed" ->
                    analyticsService.recordAppointment(type, doctorId, "COMPLETED");
            default -> { }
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
        String eventType = String.valueOf(event.get("event"));
        if ("payment.completed".equals(eventType)) {
            Object amount = event.get("amount");
            if (amount != null) {
                analyticsService.recordPayment(new BigDecimal(amount.toString()));
            }
        }
    }
}
