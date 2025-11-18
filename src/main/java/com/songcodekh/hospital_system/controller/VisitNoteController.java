  package com.songcodekh.hospital_system.controller;

import com.songcodekh.hospital_system.model.Appointment;
import com.songcodekh.hospital_system.model.VisitNote;
import com.songcodekh.hospital_system.repository.AppointmentRepository;
import com.songcodekh.hospital_system.repository.VisitNoteRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/visit-notes")
@PreAuthorize("hasAnyAuthority('ROLE_DOCTOR', 'ROLE_ADMIN', 'ROLE_STAFF')")
public class VisitNoteController {

    private final VisitNoteRepository visitNoteRepository;
    private final AppointmentRepository appointmentRepository;

    public VisitNoteController(VisitNoteRepository visitNoteRepository,
                               AppointmentRepository appointmentRepository) {
        this.visitNoteRepository = visitNoteRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @GetMapping("/for-appointment/{appointmentId}")
    public String formForAppointment(@PathVariable Long appointmentId,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   Model model) {
        Appointment appt = appointmentRepository.findById(appointmentId).orElseThrow();
        VisitNote note = visitNoteRepository.findByAppointment_Id(appointmentId).orElse(new VisitNote());
        note.setAppointment(appt);
        note.setDoctor(appt.getDoctor());

        // Debug: Print user authorities
        System.out.println("=== DEBUG: User Authorities for " + userDetails.getUsername() + " ===");
        userDetails.getAuthorities().forEach(auth ->
            System.out.println("Authority: " + auth.getAuthority())
        );

        // Check if current user can edit (not STAFF)
        boolean canEdit = userDetails.getAuthorities().stream()
                .noneMatch(auth -> auth.getAuthority().equals("ROLE_STAFF") || auth.getAuthority().equals("STAFF"));

        System.out.println("=== DEBUG: Can Edit: " + canEdit + " ===");

        model.addAttribute("note", note);
        model.addAttribute("canEdit", canEdit);
        return "visitnotes/form";
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_DOCTOR', 'ROLE_ADMIN')")
    public String save(@Valid @ModelAttribute("note") VisitNote note, BindingResult result) {
        if (result.hasErrors()) return "visitnotes/form";
        visitNoteRepository.save(note);
        return "redirect:/appointments";
    }
}
