package com.smarthospital.appointment.pattern;

import com.smarthospital.appointment.entity.Appointment;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

@Component("inPersonScheduling")
public class InPersonSchedulingStrategy implements SchedulingStrategy {

    @Override
    public boolean isSlotAvailable(Long doctorId, LocalDateTime slot, int durationMinutes, List<Appointment> existing) {
        LocalDateTime end = slot.plusMinutes(durationMinutes);
        return existing.stream().noneMatch(a -> overlaps(a.getScheduledAt(), a.getScheduledAt().plusMinutes(a.getDurationMinutes()), slot, end));
    }

    private boolean overlaps(LocalDateTime s1, LocalDateTime e1, LocalDateTime s2, LocalDateTime e2) {
        return s1.isBefore(e2) && s2.isBefore(e1);
    }
}
