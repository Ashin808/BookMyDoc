package com.BookMyDoc.BookMyDoc.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.BookMyDoc.BookMyDoc.entity.Appointment;
import com.BookMyDoc.BookMyDoc.entity.DoctorDetails;
import com.BookMyDoc.BookMyDoc.entity.Review;
import com.BookMyDoc.BookMyDoc.entity.User;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByDoctorOrderByReviewDateDesc(DoctorDetails doctor);

    List<Review> findByPatientOrderByReviewDateDesc(User patient);

    Optional<Review> findByAppointment(Appointment appointment);

    boolean existsByAppointment(Appointment appointment);
}
