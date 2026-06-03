package com.smarthospital.notification.service;

import com.smarthospital.notification.channel.NotificationChannelFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationDispatcher {

    private final NotificationChannelFactory channelFactory;

    public NotificationDispatcher(NotificationChannelFactory channelFactory) {
        this.channelFactory = channelFactory;
    }

    public void dispatch(String channelType, String recipient, String subject, String body) {
        if (recipient == null || recipient.isBlank()) {
            return;
        }
        channelFactory.getChannel(channelType).send(recipient, subject, body);
    }

    public void sendAppointmentReminder(String email, String phone, String details) {
        dispatch("EMAIL", email, "Appointment Reminder", details);
        if (phone != null) {
            dispatch("SMS", phone, "Reminder", "Appointment: " + details);
        }
    }
}
