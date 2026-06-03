package com.smarthospital.patient.controller;

import com.smarthospital.common.dto.ApiResponse;
import com.smarthospital.patient.entity.Doctor;
import com.smarthospital.patient.service.DoctorService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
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

    @PatchMapping("/{id}/availability")
    public ApiResponse<Doctor> updateAvailability(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> body) {
        return ApiResponse.ok(doctorService.updateAvailability(id, body.getOrDefault("available", true)));
    }
}
