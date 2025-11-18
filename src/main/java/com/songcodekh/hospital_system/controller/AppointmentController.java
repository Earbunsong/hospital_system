package com.songcodekh.hospital_system.controller;

import com.songcodekh.hospital_system.model.*;
import com.songcodekh.hospital_system.repository.AppointmentRepository;
import com.songcodekh.hospital_system.repository.PatientRepository;
import com.songcodekh.hospital_system.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public AppointmentController(AppointmentRepository appointmentRepository,
                                 PatientRepository patientRepository,
                                 UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    /**
     * List all appointments with filtering capabilities
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'DOCTOR')")
    public String list(@AuthenticationPrincipal UserDetails userDetails,
                       @RequestParam(value = "doctorId", required = false) Long doctorId,
                       @RequestParam(value = "patientId", required = false) Long patientId,
                       @RequestParam(value = "date", required = false) LocalDate date,
                       Model model) {
        List<Appointment> appointments;
        boolean isAdminOrStaff = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN") || auth.getAuthority().equals("ROLE_STAFF"));

        if (isAdminOrStaff) {
            // Admin and Staff can see all appointments or filter them
            if (doctorId != null) {
                appointments = appointmentRepository.findByDoctor_Id(doctorId);
            } else if (patientId != null) {
                appointments = appointmentRepository.findByPatient_Id(patientId);
            } else if (date != null) {
                LocalDateTime start = date.atStartOfDay();
                LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);
                appointments = appointmentRepository.findByDateTimeBetween(start, end);
            } else {
                appointments = appointmentRepository.findAll();
            }
        } else {
            // Doctors can only see their own appointments
            User user = userRepository.findUserByUsername(userDetails.getUsername());
            if (user != null) {
                appointments = appointmentRepository.findByDoctor_Id(user.getId());
            } else {
                appointments = List.of(); // No appointments if user not found
            }
        }

        model.addAttribute("appointments", appointments);
        // Only provide lists of all doctors/patients if the user is an admin or staff
        if (isAdminOrStaff) {
            model.addAttribute("doctors", userRepository.findUsersWithDoctorRole());
            model.addAttribute("patients", patientRepository.findAll());
        }
        model.addAttribute("doctorId", doctorId);
        model.addAttribute("patientId", patientId);
        model.addAttribute("date", date);
        model.addAttribute("adminMode", isAdminOrStaff); // Use this in the template to show/hide actions
        return "appointments/list";
    }

    /**
     * Classic appointment creation form
     */
    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public String createForm(Model model) {
        model.addAttribute("appointment", new Appointment());
        model.addAttribute("doctors", userRepository.findUsersWithDoctorRole());
        model.addAttribute("patients", patientRepository.findAll());
        model.addAttribute("statuses", AppointmentStatus.values());
        return "appointments/form";
    }


    /**
     * Create appointment without scheduling validation
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public String create(@RequestParam("patient") Long patientId,
                         @RequestParam("doctor") Long doctorId,
                         @RequestParam("dateTime") LocalDateTime dateTime,
                         @RequestParam("reason") String reason,
                         @RequestParam(value = "status", required = false) AppointmentStatus status,
                         Model model, RedirectAttributes redirectAttributes) {

        System.out.println("=== APPOINTMENT CREATE METHOD CALLED ===");
        System.out.println("Patient ID: " + patientId);
        System.out.println("Doctor ID: " + doctorId);
        System.out.println("DateTime: " + dateTime);
        System.out.println("Reason: " + reason);
        System.out.println("Status: " + status);

        // Validate required fields
        if (patientId == null || doctorId == null || dateTime == null || reason == null || reason.trim().isEmpty()) {
            model.addAttribute("errorMessage", "All required fields must be filled");
            model.addAttribute("doctors", userRepository.findUsersWithDoctorRole());
            model.addAttribute("patients", patientRepository.findAll());
            model.addAttribute("statuses", AppointmentStatus.values());
            return "appointments/form";
        }

        // Find entities by ID
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid patient ID: " + patientId));
        User doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid doctor ID: " + doctorId));

        // Create appointment
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDateTime(dateTime);
        appointment.setReason(reason.trim());
        appointment.setStatus(status != null ? status : AppointmentStatus.CONFIRMED);

        // No scheduling validation - allow appointment creation directly

        appointmentRepository.save(appointment);
        redirectAttributes.addFlashAttribute("successMessage", "Appointment scheduled successfully!");
        return "redirect:/appointments";
    }


    /**
     * Edit appointment form
     */
    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public String editForm(@PathVariable Long id, Model model) {
        Appointment appt = appointmentRepository.findById(id).orElseThrow();
        model.addAttribute("appointment", appt);
        model.addAttribute("doctors", userRepository.findUsersWithDoctorRole());
        model.addAttribute("patients", patientRepository.findAll());
        model.addAttribute("statuses", AppointmentStatus.values());
        return "appointments/form";
    }

    /**
     * Update appointment
     */
    @PostMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public String update(@PathVariable Long id, @Valid @ModelAttribute Appointment appointment, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("doctors", userRepository.findUsersWithDoctorRole());
            model.addAttribute("patients", patientRepository.findAll());
            model.addAttribute("statuses", AppointmentStatus.values());
            return "appointments/form";
        }

        // Get the existing appointment to compare
        Appointment existingAppointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid appointment Id:" + id));

        // No scheduling validation - allow appointment updates directly

        appointment.setId(id);
        appointmentRepository.save(appointment);
        redirectAttributes.addFlashAttribute("successMessage", "Appointment updated successfully!");
        return "redirect:/appointments";
    }

    /**
     * Delete appointment
     */
    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public String delete(@PathVariable Long id) {
        appointmentRepository.deleteById(id);
        return "redirect:/appointments";
    }

  }