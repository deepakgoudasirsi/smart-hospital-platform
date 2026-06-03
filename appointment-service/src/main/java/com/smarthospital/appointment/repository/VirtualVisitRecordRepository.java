package com.smarthospital.appointment.repository;

import com.smarthospital.appointment.entity.VirtualVisitRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface VirtualVisitRecordRepository extends JpaRepository<VirtualVisitRecord, Long> {
    Optional<VirtualVisitRecord> findByAppointmentId(Long appointmentId);
}
