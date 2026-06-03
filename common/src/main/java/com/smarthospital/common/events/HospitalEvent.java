package com.smarthospital.common.events;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record HospitalEvent(
        String eventId,
        String eventType,
        String source,
        Instant timestamp,
        Map<String, Object> payload
) {
    public static HospitalEvent of(String eventType, String source, Map<String, Object> payload) {
        return new HospitalEvent(
                UUID.randomUUID().toString(),
                eventType,
                source,
                Instant.now(),
                payload
        );
    }
}
