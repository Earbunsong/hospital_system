package com.songcodekh.hospital_system.controller;

import com.songcodekh.hospital_system.model.Appointment;
import com.songcodekh.hospital_system.model.VisitNote;
import com.songcodekh.hospital_system.repository.AppointmentRepository;
import com.songcodekh.hospital_system.repository.VisitNoteRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/visit-notes")
public class VisitNoteController {

    private final VisitNoteRepository visitNoteRepository;
    private final AppointmentRepository appointmentRepository;

    public VisitNoteController(VisitNoteRepository visitNoteRepository,
                               AppointmentRepository appointmentRepository) {
        this.visitNoteRepository = visitNoteRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @GetMapping("/for-appointment/{appointmentId}")
    public String formForAppointment(@PathVariable Long appointmentId, Model model) {
        Appointment appt = appointmentRepository.findById(appointmentId).orElseThrow();
        VisitNote note = visitNoteRepository.findByAppointment_Id(appointmentId).orElse(new VisitNote());
        note.setAppointment(appt);
        note.setDoctor(appt.getDoctor());
        model.addAttribute("note", note);
        return "visitnotes/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("note") VisitNote note, BindingResult result) {
        if (result.hasErrors()) return "visitnotes/form";
        visitNoteRepository.save(note);
        return "redirect:/appointments";
    }
}
