  package com.songcodekh.hospital_system.controller;

import com.songcodekh.hospital_system.model.Appointment;
import com.songcodekh.hospital_system.model.Patient;
import com.songcodekh.hospital_system.repository.AppointmentRepository;
import com.songcodekh.hospital_system.repository.PatientRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/patients")
@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
public class PatientController {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    public PatientController(PatientRepository patientRepository, AppointmentRepository appointmentRepository) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q, Model model) {
        List<Patient> patients = (q == null || q.isBlank())
                ? patientRepository.findAll()
                : patientRepository.findByNameContainingIgnoreCaseOrPhoneContainingIgnoreCase(q, q);
        model.addAttribute("patients", patients);
        model.addAttribute("q", q);
        return "patients/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "patients/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute Patient patient, BindingResult result) {
        if (result.hasErrors()) return "patients/form";
        patientRepository.save(patient);
        return "redirect:/patients";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Patient patient = patientRepository.findById(id).orElseThrow();
        model.addAttribute("patient", patient);
        return "patients/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute Patient patient, BindingResult result) {
        if (result.hasErrors()) return "patients/form";
        patient.setId(id);
        patientRepository.save(patient);
        return "redirect:/patients";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        patientRepository.deleteById(id);
        return "redirect:/patients";
    }

    @GetMapping("/{id}/history")
    public String viewHistory(@PathVariable Long id, Model model) {
        Patient patient = patientRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid patient Id:" + id));
        List<Appointment> appointments = appointmentRepository.findByPatient_Id(id);
        model.addAttribute("patient", patient);
        model.addAttribute("appointments", appointments);
        return "patients/history";
    }
}
