package com.smarthospital.notification.channel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SmsChannel implements NotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(SmsChannel.class);

    @Value("${notification.sms.enabled:false}")
    private boolean smsEnabled;

    @Override
    public String getType() {
        return "SMS";
    }

    @Override
    public void send(String recipient, String subject, String body) {
        if (smsEnabled) {
            log.info("SMS sent to {}: {}", recipient, body);
        } else {
            log.info("[SMS SIMULATION] To: {} | {}", recipient, body);
        }
    }
}
