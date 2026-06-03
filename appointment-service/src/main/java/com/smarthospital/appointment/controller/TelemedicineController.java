package com.smarthospital.appointment.controller;

import com.smarthospital.appointment.entity.Appointment;
import com.smarthospital.appointment.entity.VirtualVisitRecord;
import com.smarthospital.appointment.service.AppointmentService;
import com.smarthospital.appointment.service.TelemedicineService;
import com.smarthospital.common.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/telemedicine")
public class TelemedicineController {

    private final TelemedicineService telemedicineService;
    private final AppointmentService appointmentService;

    public TelemedicineController(TelemedicineService telemedicineService, AppointmentService appointmentService) {
        this.telemedicineService = telemedicineService;
        this.appointmentService = appointmentService;
    }

    @PostMapping("/appointments/{id}/virtual-record")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<VirtualVisitRecord> saveRecord(
            @PathVariable Long id,
            @RequestBody VirtualVisitRecord record) {
        return ApiResponse.ok(telemedicineService.saveVirtualRecord(id, record));
    }

    @GetMapping("/appointments/{id}/virtual-record")
    public ApiResponse<VirtualVisitRecord> getRecord(@PathVariable Long id) {
        return ApiResponse.ok(telemedicineService.getVirtualRecord(id));
    }

    @PostMapping("/appointments/{id}/complete")
    public ApiResponse<Appointment> complete(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String prescription = body.get("prescription");
        LocalDateTime followUp = body.containsKey("followUpDate")
                ? LocalDateTime.parse(body.get("followUpDate"))
                : null;
        return ApiResponse.ok(appointmentService.completeTelemedicine(id, prescription, followUp));
    }

    @GetMapping("/doctors/{doctorId}/consultations")
    public ApiResponse<List<Appointment>> consultationHistory(@PathVariable Long doctorId) {
        return ApiResponse.ok(appointmentService.getConsultationHistory(doctorId));
    }
}
