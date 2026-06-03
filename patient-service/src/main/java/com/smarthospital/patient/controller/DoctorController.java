package com.smarthospital.patient.controller;

import com.smarthospital.common.dto.ApiResponse;
import com.smarthospital.patient.entity.Doctor;
import com.smarthospital.patient.entity.DoctorScheduleSlot;
import com.smarthospital.patient.service.DoctorService;
import com.smarthospital.patient.service.ScheduleService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;
    private final ScheduleService scheduleService;

    public DoctorController(DoctorService doctorService, ScheduleService scheduleService) {
        this.doctorService = doctorService;
        this.scheduleService = scheduleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Doctor> create(@RequestBody Doctor doctor) {
        return ApiResponse.ok(doctorService.create(doctor));
    }

    @GetMapping("/{id}")
    public ApiResponse<Doctor> getById(@PathVariable Long id) {
        return ApiResponse.ok(doctorService.getById(id));
    }

    @GetMapping("/available")
    public ApiResponse<List<Doctor>> getAvailable() {
        return ApiResponse.ok(doctorService.getAvailable());
    }

    @GetMapping("/department/{department}")
    public ApiResponse<List<Doctor>> getByDepartment(@PathVariable String department) {
        return ApiResponse.ok(doctorService.getByDepartment(department));
    }

    @PutMapping("/{id}")
    public ApiResponse<Doctor> update(@PathVariable Long id, @RequestBody Doctor doctor) {
        return ApiResponse.ok(doctorService.update(id, doctor));
    }

    @PatchMapping("/{id}/availability")
    public ApiResponse<Doctor> updateAvailability(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> body) {
        return ApiResponse.ok(doctorService.updateAvailability(id, body.getOrDefault("available", true)));
    }

    @GetMapping("/{id}/schedule")
    public ApiResponse<List<DoctorScheduleSlot>> getSchedule(@PathVariable Long id) {
        return ApiResponse.ok(scheduleService.getSchedule(id));
    }

    @PostMapping("/{id}/schedule")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<DoctorScheduleSlot> addScheduleSlot(
            @PathVariable Long id,
            @RequestBody DoctorScheduleSlot slot) {
        slot.setDoctorId(id);
        return ApiResponse.ok(scheduleService.addSlot(slot));
    }

    @GetMapping("/{id}/schedule/check")
    public ApiResponse<Map<String, Boolean>> checkSlot(
            @PathVariable Long id,
            @RequestParam String dateTime) {
        boolean available = scheduleService.isWithinSchedule(id, java.time.LocalDateTime.parse(dateTime));
        return ApiResponse.ok(Map.of("withinSchedule", available));
    }
}
