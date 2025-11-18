  package com.songcodekh.hospital_system.controller;

import com.songcodekh.hospital_system.model.User;
import com.songcodekh.hospital_system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/doctors")
@PreAuthorize("hasRole('ADMIN')")
public class DoctorController {

    private static final Logger logger = LoggerFactory.getLogger(DoctorController.class);

    private final UserRepository userRepository;

    public DoctorController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public String list(@RequestParam(value = "specialty", required = false) String specialty, Model model) {
        logger.info("Loading doctors list with specialty filter: '{}'", specialty);

        // Get all users with DOCTOR role
        List<User> doctorUsers = userRepository.findUsersWithDoctorRole();
        logger.info("Found {} users with DOCTOR role", doctorUsers.size());

        // Log each user and their specialty
        for (User user : doctorUsers) {
            logger.info("User: {} has specialty: '{}'", user.getFullName(), user.getSpecialty());
        }

        // Filter by specialty if provided
        if (specialty != null && !specialty.isBlank()) {
            doctorUsers = doctorUsers.stream()
                    .filter(user -> user.getSpecialty() != null)
                    .filter(user -> user.getSpecialty().toLowerCase().contains(specialty.toLowerCase()))
                    .collect(Collectors.toList());
            logger.info("After filtering by specialty '{}', found {} doctors", specialty, doctorUsers.size());
        }

        model.addAttribute("doctorUsers", doctorUsers);
        model.addAttribute("specialty", specialty);
        return "doctors/list";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        logger.info("Editing doctor specialty for user: {} (current specialty: '{}')", user.getFullName(), user.getSpecialty());

        model.addAttribute("user", user);
        return "doctors/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @RequestParam String specialty, Model model, RedirectAttributes redirectAttributes) {
        logger.info("Updating doctor specialty for user ID: {}", id);
        logger.info("Form data - Specialty: '{}'", specialty);

        // Get the user by ID
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        logger.info("Found user: {} (ID: {})", user.getFullName(), user.getId());
        logger.info("Current specialty: '{}'", user.getSpecialty());
        logger.info("Setting specialty to: '{}'", specialty);

        // Update the specialty directly in the User entity
        user.setSpecialty(specialty.trim());
        userRepository.save(user);

        logger.info("Successfully updated user specialty to: '{}'", user.getSpecialty());

        redirectAttributes.addFlashAttribute("successMessage", "Doctor specialty updated successfully!");
        return "redirect:/doctors";
    }
}
