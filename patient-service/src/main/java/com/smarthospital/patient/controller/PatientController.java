package com.smarthospital.patient.controller;

import com.smarthospital.common.dto.ApiResponse;
import com.smarthospital.patient.dto.PatientRequest;
import com.smarthospital.patient.entity.Insurance;
import com.smarthospital.patient.entity.MedicalRecord;
import com.smarthospital.patient.entity.Patient;
import com.smarthospital.patient.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Patient> register(@Valid @RequestBody PatientRequest request) {
        return ApiResponse.ok("Patient registered", patientService.register(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<Patient> getById(@PathVariable Long id) {
        return ApiResponse.ok(patientService.getById(id));
    }

    @GetMapping
    public ApiResponse<List<Patient>> getAll() {
        return ApiResponse.ok(patientService.getAll());
    }

    @PutMapping("/{id}")
    public ApiResponse<Patient> update(@PathVariable Long id, @Valid @RequestBody PatientRequest request) {
        return ApiResponse.ok(patientService.update(id, request));
    }

    @GetMapping("/{id}/medical-history")
    public ApiResponse<List<MedicalRecord>> getMedicalHistory(@PathVariable Long id) {
        return ApiResponse.ok(patientService.getMedicalHistory(id));
    }

    @PostMapping("/{id}/medical-records")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MedicalRecord> addMedicalRecord(
            @PathVariable Long id,
            @RequestBody MedicalRecord record) {
        record.setPatientId(id);
        return ApiResponse.ok(patientService.addMedicalRecord(record));
    }

    @PostMapping("/{id}/insurance")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Insurance> addInsurance(@PathVariable Long id, @RequestBody Insurance insurance) {
        insurance.setPatientId(id);
        return ApiResponse.ok(patientService.addInsurance(insurance));
    }

    @GetMapping("/{id}/insurance")
    public ApiResponse<List<Insurance>> getInsurance(@PathVariable Long id) {
        return ApiResponse.ok(patientService.getInsurance(id));
    }
}
