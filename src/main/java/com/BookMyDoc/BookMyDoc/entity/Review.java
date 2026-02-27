package com.BookMyDoc.BookMyDoc.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "reviews")
public class Review {

	
	
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "review_id")
	    private Long id;

	    @OneToOne
	    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
	    private Appointment appointment;

	    @ManyToOne
	    @JoinColumn(name = "patient_id", nullable = false)
	    private User patient;

	    @ManyToOne
	    @JoinColumn(name = "doctor_id", nullable = false)
	    private DoctorDetails doctor;

	    private Integer rating;

	    private String comment;

	    @Column(name = "review_date")
	    private LocalDateTime reviewDate = LocalDateTime.now();
	    
	    //getters and setters 

		public Long getId() {
			return id;
		}

		public void setId(Long id) {
			this.id = id;
		}

		public Appointment getAppointment() {
			return appointment;
		}

		public void setAppointment(Appointment appointment) {
			this.appointment = appointment;
		}

		public User getPatient() {
			return patient;
		}

		public void setPatient(User patient) {
			this.patient = patient;
		}

		public DoctorDetails getDoctor() {
			return doctor;
		}

		public void setDoctor(DoctorDetails doctor) {
			this.doctor = doctor;
		}

		public Integer getRating() {
			return rating;
		}

		public void setRating(Integer rating) {
			this.rating = rating;
		}

		public String getComment() {
			return comment;
		}

		public void setComment(String comment) {
			this.comment = comment;
		}

		public LocalDateTime getReviewDate() {
			return reviewDate;
		}

		public void setReviewDate(LocalDateTime reviewDate) {
			this.reviewDate = reviewDate;
		}
}
