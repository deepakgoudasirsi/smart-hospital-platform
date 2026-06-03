package com.smarthospital.patient.service;

import com.smarthospital.common.exception.ResourceNotFoundException;
import com.smarthospital.patient.entity.Doctor;
import com.smarthospital.patient.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @Transactional
    public Doctor create(Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    public Doctor getById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + id));
    }

    public List<Doctor> getAvailable() {
        return doctorRepository.findByAvailableTrue();
    }

    public List<Doctor> getByDepartment(String department) {
        return doctorRepository.findByDepartment(department);
    }

    @Transactional
    public Doctor updateAvailability(Long id, boolean available) {
        Doctor doctor = getById(id);
        doctor.setAvailable(available);
        return doctorRepository.save(doctor);
    }
}
