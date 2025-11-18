package com.songcodekh.hospital_system.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ErrorController {

    @GetMapping("/doctor-profile-missing")
    public String doctorProfileMissing(@RequestParam(value = "error", required = false) String error, Model model) {
        model.addAttribute("error", error);
        return "doctor-profile-missing";
    }

    @GetMapping("/error")
    public String handleError(@RequestParam(value = "error", required = false) String error, Model model) {
        if ("doctorProfileNotLinked".equals(error)) {
            return "redirect:/doctor-profile-missing?error=" + error;
        }
        // Handle other error types if needed
        return "error";
    }
}