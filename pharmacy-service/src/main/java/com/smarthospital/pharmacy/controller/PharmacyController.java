package com.smarthospital.pharmacy.controller;

import com.smarthospital.common.dto.ApiResponse;
import com.smarthospital.pharmacy.entity.Medicine;
import com.smarthospital.pharmacy.entity.Prescription;
import com.smarthospital.pharmacy.service.PharmacyService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pharmacy")
public class PharmacyController {

    private final PharmacyService pharmacyService;

    public PharmacyController(PharmacyService pharmacyService) {
        this.pharmacyService = pharmacyService;
    }

    @PostMapping("/medicines")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Medicine> addMedicine(@RequestBody Medicine medicine) {
        return ApiResponse.ok(pharmacyService.addMedicine(medicine));
    }

    @GetMapping("/medicines")
    public ApiResponse<List<Medicine>> getInventory() {
        return ApiResponse.ok(pharmacyService.getInventory());
    }

    @GetMapping("/medicines/low-stock")
    public ApiResponse<List<Medicine>> getLowStock() {
        return ApiResponse.ok(pharmacyService.getLowStock());
    }

    @PostMapping("/prescriptions")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Prescription> createPrescription(@RequestBody Prescription prescription) {
        return ApiResponse.ok(pharmacyService.createPrescription(prescription));
    }

    @PostMapping("/prescriptions/{id}/validate")
    public ApiResponse<Prescription> validate(@PathVariable Long id) {
        return ApiResponse.ok(pharmacyService.validatePrescription(id));
    }

    @PostMapping("/prescriptions/{id}/dispense")
    public ApiResponse<Prescription> dispense(@PathVariable Long id) {
        return ApiResponse.ok(pharmacyService.dispense(id));
    }
}
