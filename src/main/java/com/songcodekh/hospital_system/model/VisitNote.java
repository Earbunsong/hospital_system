package com.songcodekh.hospital_system.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class VisitNote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    private Appointment appointment;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_doctor_id", referencedColumnName = "id")
    private User doctor; // Changed from Doctor to User

    @NotBlank
    private String summary;

    private String diagnosis;

    public VisitNote() {}

    public VisitNote(Appointment appointment, User doctor, String summary, String diagnosis) {
        this.appointment = appointment;
        this.doctor = doctor;
        this.summary = summary;
        this.diagnosis = diagnosis;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Appointment getAppointment() { return appointment; }
    public void setAppointment(Appointment appointment) { this.appointment = appointment; }

    public User getDoctor() { return doctor; }
    public void setDoctor(User doctor) { this.doctor = doctor; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
}
