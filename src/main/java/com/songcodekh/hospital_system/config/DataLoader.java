package com.songcodekh.hospital_system.config;

import com.songcodekh.hospital_system.model.*;
import com.songcodekh.hospital_system.repository.PatientRepository;
import com.songcodekh.hospital_system.repository.RoleRepository;
import com.songcodekh.hospital_system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

@Configuration
public class DataLoader {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initData(PatientRepository patients, UserRepository userRepository, RoleRepository roleRepository) {
        return args -> {
            // Seed roles if not found
            Role adminRole = roleRepository.findByName("ADMIN")
                    .orElseGet(() -> roleRepository.save(new Role("ADMIN")));
            Role staffRole = roleRepository.findByName("STAFF")
                    .orElseGet(() -> roleRepository.save(new Role("STAFF")));
            Role doctorRole = roleRepository.findByName("DOCTOR")
                    .orElseGet(() -> roleRepository.save(new Role("DOCTOR")));

            // Ensure an admin user exists, updating if necessary
            User admin = userRepository.findByUsername("admin")
                    .orElse(new User()); // Create new if not found

            // Set or update fields to ensure they are not null for the schema migration
            admin.setUsername("admin");
            admin.setFullName(admin.getFullName() != null ? admin.getFullName() : "Administrator");
            admin.setEmail(admin.getEmail() != null ? admin.getEmail() : "admin@hms.local");
            // Only update password if it's a new user or if you intend to reset it
            if (admin.getId() == null) {
                admin.setPassword(passwordEncoder.encode("Admin@2024"));
            }

            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(adminRole);
            admin.setRoles(adminRoles);
            userRepository.save(admin);

            // Create sample doctors with user accounts
            createSampleDoctors(userRepository, roleRepository, doctorRole, passwordEncoder);

            // Create sample patients
            createSamplePatients(patients);
        };
    }

    private void createSampleDoctors(UserRepository userRepository,
                                    RoleRepository roleRepository, Role doctorRole, PasswordEncoder passwordEncoder) {

        // Create sample doctors only if they don't exist
        if (userRepository.findByUsername("dr.smith").isEmpty()) {
            // Doctor 1: Dr. John Smith - Cardiologist
            User user1 = new User();
            user1.setUsername("dr.smith");
            user1.setFullName("Dr. John Smith");
            user1.setEmail("john.smith@hospital.com");
            user1.setPhoneNumber("555-0101");
            user1.setSpecialty("Cardiology");
            user1.setPassword(passwordEncoder.encode("Doctor@2024"));

            Set<Role> doctorRoles = new HashSet<>();
            doctorRoles.add(doctorRole);
            user1.setRoles(doctorRoles);
            userRepository.save(user1);
        }

        if (userRepository.findByUsername("dr.jones").isEmpty()) {
            // Doctor 2: Dr. Sarah Jones - Pediatrician
            User user2 = new User();
            user2.setUsername("dr.jones");
            user2.setFullName("Dr. Sarah Jones");
            user2.setEmail("sarah.jones@hospital.com");
            user2.setPhoneNumber("555-0102");
            user2.setSpecialty("Pediatrics");
            user2.setPassword(passwordEncoder.encode("Doctor@2024"));

            Set<Role> doctorRoles = new HashSet<>();
            doctorRoles.add(doctorRole);
            user2.setRoles(doctorRoles);
            userRepository.save(user2);
        }

        if (userRepository.findByUsername("dr.wilson").isEmpty()) {
            // Doctor 3: Dr. Michael Wilson - Orthopedic Surgeon
            User user3 = new User();
            user3.setUsername("dr.wilson");
            user3.setFullName("Dr. Michael Wilson");
            user3.setEmail("michael.wilson@hospital.com");
            user3.setPhoneNumber("555-0103");
            user3.setSpecialty("Orthopedic Surgery");
            user3.setPassword(passwordEncoder.encode("Doctor@2024"));

            Set<Role> doctorRoles = new HashSet<>();
            doctorRoles.add(doctorRole);
            user3.setRoles(doctorRoles);
            userRepository.save(user3);
        }
    }

    private void createSamplePatients(PatientRepository patientRepository) {
        // Create sample patients only if they don't exist
        if (patientRepository.count() == 0) {
            Patient patient1 = new Patient("Alice Johnson", "555-0201",
                java.time.LocalDate.of(1985, 5, 15), "Female");
            patientRepository.save(patient1);

            Patient patient2 = new Patient("Bob Smith", "555-0202",
                java.time.LocalDate.of(1990, 8, 22), "Male");
            patientRepository.save(patient2);

            Patient patient3 = new Patient("Carol Williams", "555-0203",
                java.time.LocalDate.of(1978, 3, 10), "Female");
            patientRepository.save(patient3);

            Patient patient4 = new Patient("David Brown", "555-0204",
                java.time.LocalDate.of(1995, 11, 5), "Male");
            patientRepository.save(patient4);

            Patient patient5 = new Patient("Emma Davis", "555-0205",
                java.time.LocalDate.of(2000, 2, 28), "Female");
            patientRepository.save(patient5);
        }
    }
}
