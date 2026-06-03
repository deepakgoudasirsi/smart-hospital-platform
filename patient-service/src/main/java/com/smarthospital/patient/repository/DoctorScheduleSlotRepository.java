package com.smarthospital.patient.repository;

import com.smarthospital.patient.entity.DoctorScheduleSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.DayOfWeek;
import java.util.List;

public interface DoctorScheduleSlotRepository extends JpaRepository<DoctorScheduleSlot, Long> {
    List<DoctorScheduleSlot> findByDoctorIdAndActiveTrue(Long doctorId);
    List<DoctorScheduleSlot> findByDoctorIdAndDayOfWeekAndActiveTrue(Long doctorId, DayOfWeek dayOfWeek);
}
