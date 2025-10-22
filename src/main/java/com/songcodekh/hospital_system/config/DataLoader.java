package com.songcodekh.hospital_system.config;

import com.songcodekh.hospital_system.model.Doctor;
import com.songcodekh.hospital_system.model.Patient;
import com.songcodekh.hospital_system.repository.DoctorRepository;
import com.songcodekh.hospital_system.repository.PatientRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class DataLoader {
    @Bean
    CommandLineRunner initData(PatientRepository patients, DoctorRepository doctors) {
        return args -> {
            if (patients.count() == 0) {
                patients.save(new Patient("Alice Smith", "0123456789", LocalDate.of(1990, 5, 12), "Female"));
                patients.save(new Patient("Bob Chan", "0987654321", LocalDate.of(1985, 3, 2), "Male"));
            }
            if (doctors.count() == 0) {
                doctors.save(new Doctor("Dr. John Doe", "Cardiology"));
                doctors.save(new Doctor("Dr. Jane Roe", "Pediatrics"));
            }
        };
    }
}
