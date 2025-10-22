package com.songcodekh.hospital_system.controller;

import com.songcodekh.hospital_system.model.Appointment;
import com.songcodekh.hospital_system.model.AppointmentStatus;
import com.songcodekh.hospital_system.repository.AppointmentRepository;
import com.songcodekh.hospital_system.repository.DoctorRepository;
import com.songcodekh.hospital_system.repository.PatientRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AdminController(AppointmentRepository appointmentRepository,
                           DoctorRepository doctorRepository,
                           PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    @GetMapping("/appointments")
    public String allAppointments(@RequestParam(value = "doctorId", required = false) Long doctorId,
                                  @RequestParam(value = "patientId", required = false) Long patientId,
                                  @RequestParam(value = "date", required = false) LocalDate date,
                                  Model model) {
        List<Appointment> appointments;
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
        model.addAttribute("appointments", appointments);
        model.addAttribute("doctors", doctorRepository.findAll());
        model.addAttribute("patients", patientRepository.findAll());
        model.addAttribute("doctorId", doctorId);
        model.addAttribute("patientId", patientId);
        model.addAttribute("date", date);
        model.addAttribute("adminMode", true);
        return "appointments/list";
    }

    @PostMapping("/appointments/{id}/cancel")
    public String cancel(@PathVariable Long id) {
        var appt = appointmentRepository.findById(id).orElseThrow();
        appt.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appt);
        return "redirect:/admin/appointments";
    }
}
