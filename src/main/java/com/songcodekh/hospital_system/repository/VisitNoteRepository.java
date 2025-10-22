package com.songcodekh.hospital_system.repository;

import com.songcodekh.hospital_system.model.VisitNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VisitNoteRepository extends JpaRepository<VisitNote, Long> {
    Optional<VisitNote> findByAppointment_Id(Long appointmentId);
}
