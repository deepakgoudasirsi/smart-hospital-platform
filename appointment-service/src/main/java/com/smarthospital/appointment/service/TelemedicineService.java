package com.smarthospital.appointment.service;

import com.smarthospital.appointment.entity.Appointment;
import com.smarthospital.appointment.entity.VirtualVisitRecord;
import com.smarthospital.appointment.repository.VirtualVisitRecordRepository;
import com.smarthospital.common.enums.AppointmentType;
import com.smarthospital.common.exception.BusinessException;
import com.smarthospital.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TelemedicineService {

    private final AppointmentService appointmentService;
    private final VirtualVisitRecordRepository virtualVisitRecordRepository;

    public TelemedicineService(
            AppointmentService appointmentService,
            VirtualVisitRecordRepository virtualVisitRecordRepository) {
        this.appointmentService = appointmentService;
        this.virtualVisitRecordRepository = virtualVisitRecordRepository;
    }

    @Transactional
    public VirtualVisitRecord saveVirtualRecord(Long appointmentId, VirtualVisitRecord record) {
        Appointment appointment = appointmentService.getById(appointmentId);
        if (appointment.getType() != AppointmentType.TELEMEDICINE) {
            throw new BusinessException("Appointment is not a telemedicine visit");
        }
        record.setAppointmentId(appointmentId);
        return virtualVisitRecordRepository.save(record);
    }

    public VirtualVisitRecord getVirtualRecord(Long appointmentId) {
        return virtualVisitRecordRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Virtual visit record not found"));
    }
}
