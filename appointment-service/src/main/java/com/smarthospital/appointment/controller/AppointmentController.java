package com.smarthospital.appointment.controller;

import com.smarthospital.common.dto.ApiResponse;
import com.smarthospital.appointment.dto.AppointmentRequest;
import com.smarthospital.appointment.entity.Appointment;
import com.smarthospital.appointment.entity.WaitingListEntry;
import com.smarthospital.appointment.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Appointment> book(@Valid @RequestBody AppointmentRequest request) {
        return ApiResponse.ok("Appointment booked", appointmentService.book(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<Appointment> getById(@PathVariable Long id) {
        return ApiResponse.ok(appointmentService.getById(id));
    }

    @GetMapping("/patient/{patientId}")
    public ApiResponse<List<Appointment>> getByPatient(@PathVariable Long patientId) {
        return ApiResponse.ok(appointmentService.getByPatient(patientId));
    }

    @GetMapping("/doctor/{doctorId}")
    public ApiResponse<List<Appointment>> getByDoctor(@PathVariable Long doctorId) {
        return ApiResponse.ok(appointmentService.getByDoctor(doctorId));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Appointment> cancel(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        return ApiResponse.ok(appointmentService.cancel(id, reason));
    }

    @PutMapping("/{id}/reschedule")
    public ApiResponse<Appointment> reschedule(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        LocalDateTime newTime = LocalDateTime.parse(body.get("scheduledAt"));
        return ApiResponse.ok(appointmentService.reschedule(id, newTime));
    }

    @PostMapping("/waiting-list")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<WaitingListEntry> addToWaitingList(@RequestBody WaitingListEntry entry) {
        return ApiResponse.ok(appointmentService.addToWaitingList(entry));
    }

    @GetMapping("/waiting-list/doctor/{doctorId}")
    public ApiResponse<List<WaitingListEntry>> getWaitingList(@PathVariable Long doctorId) {
        return ApiResponse.ok(appointmentService.getWaitingList(doctorId));
    }

    @PostMapping("/{id}/telemedicine/complete")
    public ApiResponse<Appointment> completeTelemedicine(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String prescription = body.get("prescription");
        LocalDateTime followUp = body.containsKey("followUpDate")
                ? LocalDateTime.parse(body.get("followUpDate"))
                : null;
        return ApiResponse.ok(appointmentService.completeTelemedicine(id, prescription, followUp));
    }
}
