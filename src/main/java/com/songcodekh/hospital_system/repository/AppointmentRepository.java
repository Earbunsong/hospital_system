package com.songcodekh.hospital_system.repository;

import com.songcodekh.hospital_system.model.Appointment;
import com.songcodekh.hospital_system.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctor_Id(Long doctorId);
    List<Appointment> findByPatient_Id(Long patientId);
    List<Appointment> findByDoctor_IdAndStatus(Long doctorId, AppointmentStatus status);
    List<Appointment> findByPatient_IdAndStatus(Long patientId, AppointmentStatus status);
    List<Appointment> findByDateTimeBetween(LocalDateTime start, LocalDateTime end);
}
