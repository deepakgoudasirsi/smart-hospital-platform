package com.smarthospital.notification.kafka;

import com.smarthospital.notification.service.NotificationDispatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
@org.springframework.context.annotation.Profile("!local")
public class EventConsumer {

    private static final Logger log = LoggerFactory.getLogger(EventConsumer.class);
    private final NotificationDispatcher dispatcher;

    public EventConsumer(NotificationDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    @KafkaListener(topics = "hospital.appointment.events", groupId = "notification-service")
    public void onAppointmentEvent(Map<String, Object> event) {
        String eventType = String.valueOf(event.get("event"));
        log.info("Received appointment event: {}", eventType);

        if ("appointment.booked".equals(eventType) || "appointment.reminder".equals(eventType)) {
            dispatcher.sendAppointmentReminder(
                    "patient@example.com",
                    "+10000000000",
                    "Appointment #" + event.get("appointmentId") + " at " + event.get("scheduledAt"));
        }
    }

    @KafkaListener(topics = "hospital.billing.events", groupId = "notification-service")
    public void onBillingEvent(Map<String, Object> event) {
        if ("payment.completed".equals(String.valueOf(event.get("event")))) {
            dispatcher.dispatch("EMAIL", "patient@example.com",
                    "Payment Confirmation",
                    "Payment received for invoice " + event.get("invoiceId"));
        }
    }

    @KafkaListener(topics = "hospital.pharmacy.events", groupId = "notification-service")
    public void onPharmacyEvent(Map<String, Object> event) {
        if ("pharmacy.stock.low".equals(String.valueOf(event.get("event")))) {
            dispatcher.dispatch("EMAIL", "pharmacy@smarthospital.local",
                    "Low Stock Alert",
                    "Medicine " + event.get("name") + " (SKU: " + event.get("sku") + ") is low.");
        }
    }
}
