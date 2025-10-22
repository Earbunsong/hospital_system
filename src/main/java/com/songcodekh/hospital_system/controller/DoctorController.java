package com.songcodekh.hospital_system.controller;

import com.songcodekh.hospital_system.model.Doctor;
import com.songcodekh.hospital_system.repository.DoctorRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/doctors")
public class DoctorController {

    private final DoctorRepository doctorRepository;

    public DoctorController(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @GetMapping
    public String list(@RequestParam(value = "specialty", required = false) String specialty, Model model) {
        List<Doctor> doctors = (specialty == null || specialty.isBlank())
                ? doctorRepository.findAll()
                : doctorRepository.findBySpecialtyContainingIgnoreCase(specialty);
        model.addAttribute("doctors", doctors);
        model.addAttribute("specialty", specialty);
        return "doctors/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("doctor", new Doctor());
        return "doctors/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute Doctor doctor, BindingResult result) {
        if (result.hasErrors()) return "doctors/form";
        doctorRepository.save(doctor);
        return "redirect:/doctors";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Doctor doctor = doctorRepository.findById(id).orElseThrow();
        model.addAttribute("doctor", doctor);
        return "doctors/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute Doctor doctor, BindingResult result) {
        if (result.hasErrors()) return "doctors/form";
        doctor.setId(id);
        doctorRepository.save(doctor);
        return "redirect:/doctors";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        doctorRepository.deleteById(id);
        return "redirect:/doctors";
    }
}
