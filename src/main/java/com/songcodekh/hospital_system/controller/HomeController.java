package com.songcodekh.hospital_system.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String home(@AuthenticationPrincipal UserDetails userDetails) {
        // Redirect based on user role
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        boolean isStaff = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_STAFF"));
        boolean isDoctor = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_DOCTOR"));

        if (isAdmin || isStaff) {
            return "redirect:/appointments";  // Admin and Staff go to appointments (can manage patients too)
        } else if (isDoctor) {
            return "redirect:/appointments";  // Doctors go to their appointments
        } else {
            return "redirect:/login";  // Fallback to login
        }
    }
}
