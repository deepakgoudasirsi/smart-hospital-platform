package com.smarthospital.notification.channel;

/** Strategy pattern for notification delivery channels. */
public interface NotificationChannel {
    String getType();
    void send(String recipient, String subject, String body);
}
