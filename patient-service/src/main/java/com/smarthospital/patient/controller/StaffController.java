package com.smarthospital.patient.controller;

import com.smarthospital.common.dto.ApiResponse;
import com.smarthospital.patient.entity.Staff;
import com.smarthospital.patient.service.StaffService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Staff> create(@RequestBody Staff staff) {
        return ApiResponse.ok(staffService.create(staff));
    }

    @GetMapping
    public ApiResponse<List<Staff>> getAll() {
        return ApiResponse.ok(staffService.getAllActive());
    }

    @GetMapping("/{id}")
    public ApiResponse<Staff> getById(@PathVariable Long id) {
        return ApiResponse.ok(staffService.getById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<Staff> update(@PathVariable Long id, @RequestBody Staff staff) {
        return ApiResponse.ok(staffService.update(id, staff));
    }
}
