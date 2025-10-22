package com.songcodekh.hospital_system.repository;

import com.songcodekh.hospital_system.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    List<Patient> findByNameContainingIgnoreCaseOrPhoneContainingIgnoreCase(String name, String phone);
}
