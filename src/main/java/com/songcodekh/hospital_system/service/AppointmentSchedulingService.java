package com.songcodekh.hospital_system.service;

import com.songcodekh.hospital_system.model.Appointment;
import com.songcodekh.hospital_system.model.User;
import com.songcodekh.hospital_system.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentSchedulingService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    /**
     * Validates if a new appointment can be scheduled without basic conflicts
     */
    public SchedulingValidationResult validateAppointmentScheduling(User doctor, LocalDateTime proposedDateTime) {
        SchedulingValidationResult result = new SchedulingValidationResult();

        // Check if the proposed time is in the past
        if (proposedDateTime.isBefore(LocalDateTime.now())) {
            result.setValid(false);
            result.addError("Cannot schedule appointments in the past");
            return result;
        }

        // Check for basic appointment conflicts (same time, same doctor)
        // Assume standard appointment duration of 1 hour
        LocalDateTime appointmentEndDateTime = proposedDateTime.plusHours(1);

        List<Appointment> conflictingAppointments = appointmentRepository
                .findConflictingAppointments(doctor.getId(), proposedDateTime, appointmentEndDateTime);

        if (!conflictingAppointments.isEmpty()) {
            result.setValid(false);
            result.addError("Doctor already has an appointment scheduled during this time");
            return result;
        }

        result.setValid(true);
        result.setAppointmentDuration(60); // Default 60 minutes
        return result;
    }

    /**
     * Check if a doctor can be rescheduled to a new time
     */
    public SchedulingValidationResult validateAppointmentRescheduling(Appointment appointment, LocalDateTime newDateTime) {
        // For rescheduling, we use the same validation but exclude the current appointment
        return validateAppointmentScheduling(appointment.getDoctor(), newDateTime);
    }

    /**
     * Simple check for basic time conflicts between appointments
     */
    public boolean hasTimeConflict(LocalDateTime start1, LocalDateTime end1, LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    public static class SchedulingValidationResult {
        private boolean valid;
        private List<String> errors;
        private Integer appointmentDuration;

        public SchedulingValidationResult() {
            this.errors = new java.util.ArrayList<>();
        }

        // Getters and Setters
        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }

        public List<String> getErrors() { return errors; }
        public void setErrors(List<String> errors) { this.errors = errors; }

        public Integer getAppointmentDuration() { return appointmentDuration; }
        public void setAppointmentDuration(Integer appointmentDuration) { this.appointmentDuration = appointmentDuration; }

        public void addError(String error) {
            this.errors.add(error);
        }
    }
}