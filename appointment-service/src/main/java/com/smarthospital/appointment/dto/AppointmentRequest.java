package com.smarthospital.appointment.dto;

import com.smarthospital.common.enums.AppointmentType;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record AppointmentRequest(
        @NotNull Long patientId,
        @NotNull Long doctorId,
        @NotNull LocalDateTime scheduledAt,
        int durationMinutes,
        AppointmentType type,
        String reason
) {}
