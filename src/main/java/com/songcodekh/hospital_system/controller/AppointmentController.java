package com.songcodekh.hospital_system.controller;

import com.songcodekh.hospital_system.model.*;
import com.songcodekh.hospital_system.repository.AppointmentRepository;
import com.songcodekh.hospital_system.repository.DoctorRepository;
import com.songcodekh.hospital_system.repository.PatientRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentController(AppointmentRepository appointmentRepository,
                                 PatientRepository patientRepository,
                                 DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    @GetMapping
    public String list(@RequestParam(value = "doctorId", required = false) Long doctorId,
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
        model.addAttribute("adminMode", false);
        return "appointments/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("appointment", new Appointment());
        model.addAttribute("doctors", doctorRepository.findAll());
        model.addAttribute("patients", patientRepository.findAll());
        model.addAttribute("statuses", AppointmentStatus.values());
        return "appointments/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute Appointment appointment, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("doctors", doctorRepository.findAll());
            model.addAttribute("patients", patientRepository.findAll());
            model.addAttribute("statuses", AppointmentStatus.values());
            return "appointments/form";
        }
        appointmentRepository.save(appointment);
        return "redirect:/appointments";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Appointment appt = appointmentRepository.findById(id).orElseThrow();
        model.addAttribute("appointment", appt);
        model.addAttribute("doctors", doctorRepository.findAll());
        model.addAttribute("patients", patientRepository.findAll());
        model.addAttribute("statuses", AppointmentStatus.values());
        return "appointments/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute Appointment appointment, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("doctors", doctorRepository.findAll());
            model.addAttribute("patients", patientRepository.findAll());
            model.addAttribute("statuses", AppointmentStatus.values());
            return "appointments/form";
        }
        appointment.setId(id);
        appointmentRepository.save(appointment);
        return "redirect:/appointments";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        appointmentRepository.deleteById(id);
        return "redirect:/appointments";
    }
}
