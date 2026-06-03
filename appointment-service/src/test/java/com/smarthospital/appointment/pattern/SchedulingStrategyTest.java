package com.smarthospital.appointment.pattern;

import com.smarthospital.appointment.entity.Appointment;
import com.smarthospital.common.enums.AppointmentStatus;
import com.smarthospital.common.enums.AppointmentType;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SchedulingStrategyTest {

    private final InPersonSchedulingStrategy inPerson = new InPersonSchedulingStrategy();
    private final TelemedicineSchedulingStrategy telemedicine = new TelemedicineSchedulingStrategy();

    @Test
    void inPerson_rejectsOverlappingSlot() {
        LocalDateTime slot = LocalDateTime.of(2026, 6, 10, 10, 0);
        Appointment existing = appointment(1L, slot, 30);

        assertFalse(inPerson.isSlotAvailable(1L, slot, 30, List.of(existing)));
        assertTrue(inPerson.isSlotAvailable(1L, slot.plusHours(2), 30, List.of(existing)));
    }

    @Test
    void telemedicine_allowsTwoConcurrent() {
        LocalDateTime slot = LocalDateTime.of(2026, 6, 10, 10, 0);
        Appointment a1 = appointment(1L, slot, 30);
        Appointment a2 = appointment(2L, slot, 30);

        assertTrue(telemedicine.isSlotAvailable(1L, slot, 30, List.of(a1)));
        assertFalse(telemedicine.isSlotAvailable(1L, slot, 30, List.of(a1, a2)));
    }

    private Appointment appointment(Long doctorId, LocalDateTime start, int duration) {
        Appointment a = new Appointment();
        a.setDoctorId(doctorId);
        a.setScheduledAt(start);
        a.setDurationMinutes(duration);
        a.setType(AppointmentType.IN_PERSON);
        a.setStatus(AppointmentStatus.SCHEDULED);
        return a;
    }
}
