package com.smarthospital.patient.service;

import com.smarthospital.common.exception.ResourceNotFoundException;
import com.smarthospital.patient.entity.Staff;
import com.smarthospital.patient.repository.StaffRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class StaffService {

    private final StaffRepository staffRepository;

    public StaffService(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    @Transactional
    public Staff create(Staff staff) {
        return staffRepository.save(staff);
    }

    public Staff getById(Long id) {
        return staffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + id));
    }

    public List<Staff> getAllActive() {
        return staffRepository.findByActiveTrue();
    }

    @Transactional
    public Staff update(Long id, Staff updated) {
        Staff staff = getById(id);
        staff.setFirstName(updated.getFirstName());
        staff.setLastName(updated.getLastName());
        staff.setEmail(updated.getEmail());
        staff.setPhone(updated.getPhone());
        staff.setDepartment(updated.getDepartment());
        staff.setEmployeeId(updated.getEmployeeId());
        if (updated.getRoleEnum() != null) {
            staff.setRoleEnum(updated.getRoleEnum());
        }
        staff.setActive(updated.isActive());
        return staffRepository.save(staff);
    }
}
