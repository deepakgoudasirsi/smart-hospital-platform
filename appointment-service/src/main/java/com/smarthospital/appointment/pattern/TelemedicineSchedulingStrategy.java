package com.smarthospital.appointment.pattern;

import com.smarthospital.appointment.entity.Appointment;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

@Component("telemedicineScheduling")
public class TelemedicineSchedulingStrategy implements SchedulingStrategy {

    private static final int MAX_CONCURRENT = 2;

    @Override
    public boolean isSlotAvailable(Long doctorId, LocalDateTime slot, int durationMinutes, List<Appointment> existing) {
        LocalDateTime end = slot.plusMinutes(durationMinutes);
        long overlapping = existing.stream()
                .filter(a -> overlaps(a.getScheduledAt(), a.getScheduledAt().plusMinutes(a.getDurationMinutes()), slot, end))
                .count();
        return overlapping < MAX_CONCURRENT;
    }

    private boolean overlaps(LocalDateTime s1, LocalDateTime e1, LocalDateTime s2, LocalDateTime e2) {
        return s1.isBefore(e2) && s2.isBefore(e1);
    }
}
