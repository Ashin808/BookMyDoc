package com.BookMyDoc.BookMyDoc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.BookMyDoc.BookMyDoc.entity.Appointment;
import com.BookMyDoc.BookMyDoc.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    void deleteByAppointment(Appointment appointment);

    List<Payment> findByAppointment_Doctor_Id(Long doctorId);
}