package com.smarthospital.appointment.pattern;

import com.smarthospital.appointment.entity.Appointment;
import java.time.LocalDateTime;
import java.util.List;

/** Strategy pattern for appointment slot validation. */
public interface SchedulingStrategy {
    boolean isSlotAvailable(Long doctorId, LocalDateTime slot, int durationMinutes, List<Appointment> existing);
}
