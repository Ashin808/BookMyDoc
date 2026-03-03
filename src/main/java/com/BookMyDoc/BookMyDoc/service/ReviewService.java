package com.BookMyDoc.BookMyDoc.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.BookMyDoc.BookMyDoc.entity.Appointment;
import com.BookMyDoc.BookMyDoc.entity.DoctorDetails;
import com.BookMyDoc.BookMyDoc.entity.Review;
import com.BookMyDoc.BookMyDoc.entity.User;
import com.BookMyDoc.BookMyDoc.enums.AppointmentStatus;
import com.BookMyDoc.BookMyDoc.repository.AppointmentRepository;
import com.BookMyDoc.BookMyDoc.repository.DoctorDetailsRepository;
import com.BookMyDoc.BookMyDoc.repository.ReviewRepository;
import com.BookMyDoc.BookMyDoc.repository.UserRepository;

@Service
public class ReviewService {

    @Autowired private ReviewRepository reviewRepository;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private DoctorDetailsRepository doctorDetailsRepository;

    // Submit a review
    public void submitReview(Long appointmentId, String patientEmail, Integer rating, String comment) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new RuntimeException("You can only review completed appointments");
        }

        if (reviewRepository.existsByAppointment(appointment)) {
            throw new RuntimeException("You have already reviewed this appointment");
        }

        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Review review = new Review();
        review.setAppointment(appointment);
        review.setPatient(patient);
        review.setDoctor(appointment.getDoctor());
        review.setRating(rating);
        review.setComment(comment);
        review.setReviewDate(LocalDateTime.now());

        reviewRepository.save(review);
    }

    // Edit a review
    public void editReview(Long reviewId, String patientEmail, Integer rating, String comment) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        if (!review.getPatient().getEmail().equals(patientEmail)) {
            throw new RuntimeException("You are not authorized to edit this review");
        }

        review.setRating(rating);
        review.setComment(comment);
        review.setReviewDate(LocalDateTime.now());

        reviewRepository.save(review);
    }

    // Delete a review
    public void deleteReview(Long reviewId, String patientEmail) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        if (!review.getPatient().getEmail().equals(patientEmail)) {
            throw new RuntimeException("You are not authorized to delete this review");
        }

        reviewRepository.delete(review);
    }

    // Get all reviews for a doctor
    public List<Review> getReviewsForDoctor(Long doctorId) {
        DoctorDetails doctor = doctorDetailsRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        return reviewRepository.findByDoctorOrderByReviewDateDesc(doctor);
    }

    // Get all reviews by a patient
    public List<Review> getReviewsByPatient(String email) {
        User patient = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return reviewRepository.findByPatientOrderByReviewDateDesc(patient);
    }

    // Check if a patient already reviewed a specific appointment
    public boolean hasReviewed(Long appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .map(reviewRepository::existsByAppointment)
                .orElse(false);
    }

    // Get average rating for a doctor
    public double getAverageRating(Long doctorId) {
        List<Review> reviews = getReviewsForDoctor(doctorId);
        if (reviews.isEmpty()) return 0.0;
        return reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
    }
}
