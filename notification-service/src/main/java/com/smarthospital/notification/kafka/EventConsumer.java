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

        String email = stringVal(event.get("patientEmail"));
        String phone = stringVal(event.get("patientPhone"));
        String details = "Appointment #" + event.get("appointmentId") + " at " + event.get("scheduledAt");

        if ("appointment.booked".equals(eventType)) {
            dispatcher.sendAppointmentReminder(email, phone, details);
        } else if ("appointment.reminder".equals(eventType)) {
            dispatcher.sendAppointmentReminder(email, phone, "REMINDER: " + details);
        } else if ("waitinglist.slot.available".equals(eventType)) {
            dispatcher.dispatch("SMS", phone, "Slot Available",
                    "A slot opened with doctor " + event.get("doctorId") + ". Book now.");
        }
    }

    @KafkaListener(topics = "hospital.billing.events", groupId = "notification-service")
    public void onBillingEvent(Map<String, Object> event) {
        if ("payment.completed".equals(String.valueOf(event.get("event")))) {
            String email = stringVal(event.get("patientEmail"));
            dispatcher.dispatch("EMAIL", email,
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

    private String stringVal(Object value) {
        return value != null ? value.toString() : "";
    }
}
