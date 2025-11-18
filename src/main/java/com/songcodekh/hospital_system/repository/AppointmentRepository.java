package com.songcodekh.hospital_system.repository;

import com.songcodekh.hospital_system.model.Appointment;
import com.songcodekh.hospital_system.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctor_Id(Long doctorId);
    List<Appointment> findByPatient_Id(Long patientId);
    List<Appointment> findByDoctor_IdAndStatus(Long doctorId, AppointmentStatus status);
    List<Appointment> findByPatient_IdAndStatus(Long patientId, AppointmentStatus status);
    List<Appointment> findByDateTimeBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId " +
           "AND a.status NOT IN ('CANCELLED') " +
           "AND a.dateTime < :endTime AND a.dateTime >= :startTime")
    List<Appointment> findConflictingAppointments(@Param("doctorId") Long doctorId,
                                                  @Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.doctor.id = :doctorId " +
           "AND a.status NOT IN ('CANCELLED') " +
           "AND DATE(a.dateTime) = DATE(:dateTime)")
    Long countAppointmentsForDoctorOnDate(@Param("doctorId") Long doctorId,
                                          @Param("dateTime") LocalDateTime dateTime);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId " +
           "AND a.status NOT IN ('CANCELLED') " +
           "AND DATE(a.dateTime) = DATE(:dateTime)")
    List<Appointment> findAppointmentsForDoctorOnDate(@Param("doctorId") Long doctorId,
                                                      @Param("dateTime") LocalDateTime dateTime);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId " +
           "AND a.status NOT IN ('CANCELLED', 'COMPLETED') " +
           "AND a.dateTime > :now ORDER BY a.dateTime")
    List<Appointment> findUpcomingAppointmentsForDoctor(@Param("doctorId") Long doctorId,
                                                        @Param("now") LocalDateTime now);
}
