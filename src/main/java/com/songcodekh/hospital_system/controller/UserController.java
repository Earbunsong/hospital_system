  package com.songcodekh.hospital_system.controller;

import com.songcodekh.hospital_system.model.Role;
import com.songcodekh.hospital_system.model.User;
import com.songcodekh.hospital_system.repository.RoleRepository;
import com.songcodekh.hospital_system.repository.UserRepository;
import com.songcodekh.hospital_system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/users")
@PreAuthorize("hasRole('ADMIN')")
  public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserController(UserService userService, UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String listUsers(Model model) {
        List<User> users = userService.findAllUsers();
        model.addAttribute("users", users);
        return "users/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        User user = new User();
        List<Role> roles = roleRepository.findAll();
        model.addAttribute("user", user);
        model.addAttribute("roles", roles);
        model.addAttribute("pageTitle", "Create New User");
        return "users/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        User user = userService.findUserById(id);
        if (user == null) {
            return "redirect:/users";
        }
        // It's important to not pass the encoded password to the form for editing.
        // We'll handle password updates separately if needed.
        user.setPassword(""); // Clear password for the form
        List<Role> roles = roleRepository.findAll();
        model.addAttribute("user", user);
        model.addAttribute("roles", roles);
        model.addAttribute("pageTitle", "Edit User (ID: " + id + ")");
        return "users/form";
    }

    @PostMapping("/save")
    public String saveUser(@Valid @ModelAttribute User user, BindingResult result, @RequestParam(required = false) List<Long> roleIds, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            // If there are errors, re-fetch the roles to populate the form again
            model.addAttribute("roles", roleRepository.findAll());
            return "users/form";
        }

        // Check if username or email already exists for another user
        User existingUserByUsername = userService.findUserByUsername(user.getUsername());
        if (existingUserByUsername != null && !existingUserByUsername.getId().equals(user.getId())) {
            result.rejectValue("username", "error.user", "There is already a user registered with that username");
            model.addAttribute("roles", roleRepository.findAll());
            return "users/form";
        }
        User existingUserByEmail = userService.findUserByEmail(user.getEmail());
        if (existingUserByEmail != null && !existingUserByEmail.getId().equals(user.getId())) {
            result.rejectValue("email", "error.user", "There is already a user registered with that email");
            model.addAttribute("roles", roleRepository.findAll());
            return "users/form";
        }

        Set<Role> selectedRoles = new HashSet<>();
        if (roleIds != null) {
            for (Long roleId : roleIds) {
                Role role = roleRepository.findById(roleId).orElseThrow(() -> new IllegalArgumentException("Invalid role Id:" + roleId));
                selectedRoles.add(role);
            }
        }

        if (user.getId() == null) {
            // This is a new user
            user.setRoles(selectedRoles);
            // Encode password before saving
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            userRepository.save(user);
            redirectAttributes.addFlashAttribute("successMessage", "User created successfully!");
        } else {
            // This is an existing user update
            User existingUser = userService.findUserById(user.getId());
            if (existingUser != null) {
                // Update user details
                existingUser.setUsername(user.getUsername());
                existingUser.setFullName(user.getFullName());
                existingUser.setEmail(user.getEmail());
                existingUser.setPhoneNumber(user.getPhoneNumber());

                // Only update password if a new one is provided
                if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                    existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
                }
                // Update roles
                existingUser.setRoles(selectedRoles);
                userRepository.save(existingUser);
                redirectAttributes.addFlashAttribute("successMessage", "User updated successfully!");
            }
        }
        return "redirect:/users";
    }

    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        // Prevent admin from deleting themselves
        // You might get the current logged-in user's username and compare it
        // For simplicity, we'll just prevent deleting user with ID 1 (assuming it's the main admin)
        if (id == 1) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete the main admin user.");
        } else {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "User deleted successfully!");
        }
        return "redirect:/users";
    }
}
