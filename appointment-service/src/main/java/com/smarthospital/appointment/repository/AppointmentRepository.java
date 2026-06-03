package com.smarthospital.appointment.repository;

import com.smarthospital.appointment.entity.Appointment;
import com.smarthospital.common.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientId(Long patientId);
    List<Appointment> findByDoctorId(Long doctorId);

    @Query("SELECT a FROM Appointment a WHERE a.doctorId = :doctorId AND a.scheduledAt BETWEEN :start AND :end AND a.status NOT IN ('CANCELLED')")
    List<Appointment> findDoctorSchedule(Long doctorId, LocalDateTime start, LocalDateTime end);

    long countByStatusAndScheduledAtBetween(AppointmentStatus status, LocalDateTime start, LocalDateTime end);

    List<Appointment> findByDoctorIdAndStatusOrderByScheduledAtDesc(Long doctorId, AppointmentStatus status);
}
