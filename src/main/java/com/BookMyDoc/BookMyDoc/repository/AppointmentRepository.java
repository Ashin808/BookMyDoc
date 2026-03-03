package com.BookMyDoc.BookMyDoc.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.BookMyDoc.BookMyDoc.entity.Appointment;
import com.BookMyDoc.BookMyDoc.entity.DoctorDetails;
import com.BookMyDoc.BookMyDoc.entity.User;
import com.BookMyDoc.BookMyDoc.enums.AppointmentStatus;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDoctor_IdAndPatient_Email(Long doctorId, String email);

    Optional<Appointment> findByAvailabilitySlot_IdAndPatient_Email(Long slotId, String email);

    // NEW - for My Appointments page
    List<Appointment> findByPatient(User patient);
    
    List<Appointment> findByDoctor_Id(Long doctorId);
    
    
    @Query("SELECT a FROM Appointment a " +
    	       "JOIN FETCH a.availabilitySlot s " +
    	       "JOIN FETCH a.patient " +
    	       "LEFT JOIN FETCH a.payment " +
    	       "WHERE s.doctor.id = :doctorId")
    	List<Appointment> findByDoctorIdWithDetails(@Param("doctorId") Long doctorId);
    
    @Query("SELECT a FROM Appointment a WHERE a.status = 'SCHEDULED' " +
    	       "AND (a.appointmentDate < :today OR " +
    	       "(a.appointmentDate = :today AND a.appointmentTime < :now))")
    	List<Appointment> findPastScheduledAppointments(
    	    @Param("today") LocalDate today, 
    	    @Param("now") LocalTime now);
    
    
    
    List<Appointment> findByDoctor_IdAndStatusAndAppointmentDateGreaterThanEqual(
    	    Long doctorId, AppointmentStatus status, LocalDate date);
    
    List<Appointment> findByStatus(AppointmentStatus status);
    
    List<Appointment> findAllByOrderByAppointmentDateDescAppointmentTimeDesc();
    List<Appointment> findByStatusOrderByAppointmentDateDescAppointmentTimeDesc(AppointmentStatus status);
    
    
    List<Appointment> findByDoctor(DoctorDetails doctor);
}