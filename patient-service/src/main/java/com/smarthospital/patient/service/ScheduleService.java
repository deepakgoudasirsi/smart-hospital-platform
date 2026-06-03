package com.smarthospital.patient.service;

import com.smarthospital.common.exception.BusinessException;
import com.smarthospital.common.exception.ResourceNotFoundException;
import com.smarthospital.patient.entity.DoctorScheduleSlot;
import com.smarthospital.patient.repository.DoctorScheduleSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ScheduleService {

    private final DoctorScheduleSlotRepository slotRepository;
    private final DoctorService doctorService;

    public ScheduleService(DoctorScheduleSlotRepository slotRepository, DoctorService doctorService) {
        this.slotRepository = slotRepository;
        this.doctorService = doctorService;
    }

    @Transactional
    public DoctorScheduleSlot addSlot(DoctorScheduleSlot slot) {
        doctorService.getById(slot.getDoctorId());
        if (slot.getEndTime().isBefore(slot.getStartTime()) || slot.getEndTime().equals(slot.getStartTime())) {
            throw new BusinessException("End time must be after start time");
        }
        return slotRepository.save(slot);
    }

    public List<DoctorScheduleSlot> getSchedule(Long doctorId) {
        doctorService.getById(doctorId);
        return slotRepository.findByDoctorIdAndActiveTrue(doctorId);
    }

    public boolean isWithinSchedule(Long doctorId, LocalDateTime dateTime) {
        DayOfWeek day = dateTime.getDayOfWeek();
        LocalTime time = dateTime.toLocalTime();
        List<DoctorScheduleSlot> slots = slotRepository.findByDoctorIdAndDayOfWeekAndActiveTrue(doctorId, day);
        if (slots.isEmpty()) {
            return true;
        }
        return slots.stream().anyMatch(s -> s.contains(time));
    }

    @Transactional
    public void deleteSlot(Long slotId) {
        DoctorScheduleSlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule slot not found: " + slotId));
        slot.setActive(false);
        slotRepository.save(slot);
    }
}
