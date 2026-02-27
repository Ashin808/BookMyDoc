package com.BookMyDoc.BookMyDoc.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.BookMyDoc.BookMyDoc.entity.Appointment;
import com.BookMyDoc.BookMyDoc.entity.User;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDoctor_IdAndPatient_Email(Long doctorId, String email);

    Optional<Appointment> findByAvailabilitySlot_IdAndPatient_Email(Long slotId, String email);

    // NEW - for My Appointments page
    List<Appointment> findByPatient(User patient);
}