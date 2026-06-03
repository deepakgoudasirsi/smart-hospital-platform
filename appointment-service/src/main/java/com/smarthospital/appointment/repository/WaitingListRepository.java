package com.smarthospital.appointment.repository;

import com.smarthospital.appointment.entity.WaitingListEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WaitingListRepository extends JpaRepository<WaitingListEntry, Long> {
    List<WaitingListEntry> findByDoctorIdOrderByPriorityDescCreatedAtAsc(Long doctorId);
}
