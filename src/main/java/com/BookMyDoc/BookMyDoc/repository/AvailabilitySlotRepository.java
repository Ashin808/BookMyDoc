package com.BookMyDoc.BookMyDoc.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.BookMyDoc.BookMyDoc.entity.AvailabilitySlot;

public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, Long> {

    List<AvailabilitySlot> findByDoctor_Id(Long doctorId);
    List<AvailabilitySlot> findByDoctor_IdAndSlotDate(Long doctorId, LocalDate date);
    List<AvailabilitySlot> findByDoctorId(Long doctorId);
    List<AvailabilitySlot> findByDoctor_IdAndSlotDateAfter(Long doctorId, LocalDate date);
    void deleteByDoctor_IdAndSlotDateAfter(Long doctorId, LocalDate date);
    List<AvailabilitySlot> findByDoctor_IdAndSlotDateBetween(Long doctorId, LocalDate startDate, LocalDate endDate);
    List<AvailabilitySlot> findByDoctor_IdAndStatusOrderBySlotDateAscStartTimeAsc(
            Long doctorId, com.BookMyDoc.BookMyDoc.enums.SlotStatus status);
    List<AvailabilitySlot> findByDoctor_IdOrderBySlotDateAscStartTimeAsc(Long doctorId);
    List<AvailabilitySlot> findByDoctor_IdAndSlotDateOrderByStartTimeAsc(Long doctorId, LocalDate slotDate);

    // NEW — fixes N+1 query problem
    @Query("SELECT s FROM AvailabilitySlot s " +
           "LEFT JOIN FETCH s.appointment a " +
           "LEFT JOIN FETCH a.payment " +
           "WHERE s.doctor.id = :doctorId " +
           "ORDER BY s.slotDate ASC, s.startTime ASC")
    List<AvailabilitySlot> findByDoctorIdWithAppointmentAndPayment(@Param("doctorId") Long doctorId);
}