package com.smarthospital.patient.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record PatientRequest(
        Long userId,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @Email String email,
        String phone,
        LocalDate dateOfBirth,
        String gender,
        String bloodGroup,
        String address,
        String emergencyContact,
        String emergencyPhone
) {}
