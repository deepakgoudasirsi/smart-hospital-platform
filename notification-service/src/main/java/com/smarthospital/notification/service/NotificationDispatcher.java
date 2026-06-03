package com.smarthospital.notification.service;

import com.smarthospital.notification.channel.NotificationChannel;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class NotificationDispatcher {

    private final Map<String, NotificationChannel> channels;

    public NotificationDispatcher(List<NotificationChannel> channelList) {
        this.channels = channelList.stream()
                .collect(Collectors.toMap(NotificationChannel::getType, Function.identity()));
    }

    public void dispatch(String channelType, String recipient, String subject, String body) {
        NotificationChannel channel = channels.get(channelType);
        if (channel != null) {
            channel.send(recipient, subject, body);
        }
    }

    public void sendAppointmentReminder(String email, String phone, String details) {
        dispatch("EMAIL", email, "Appointment Reminder", details);
        if (phone != null) {
            dispatch("SMS", phone, "Reminder", "Appointment: " + details);
        }
    }
}
