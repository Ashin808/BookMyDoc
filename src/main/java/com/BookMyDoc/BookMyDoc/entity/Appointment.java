package com.BookMyDoc.BookMyDoc.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.BookMyDoc.BookMyDoc.enums.AppointmentStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "appointments")



public class Appointment {
	
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "appointment_id")
	    private Long id;

	    @ManyToOne
	    @JoinColumn(name = "patient_id", nullable = false)
	    private User patient;

	    @ManyToOne
	    @JoinColumn(name = "doctor_id", nullable = false)
	    private DoctorDetails doctor;

	    @Column(name = "appointment_date", nullable = false)
	    private LocalDate appointmentDate;

	    @Column(name = "appointment_time", nullable = false)
	    private LocalTime appointmentTime;

	    @Enumerated(EnumType.STRING)
	    private AppointmentStatus status = AppointmentStatus.SCHEDULED;

	    @Column(name = "created_at")
	    private LocalDateTime createdAt = LocalDateTime.now();
	    
	    @ManyToOne
	    @JoinColumn(name = "slot_id", nullable = false)
	    private AvailabilitySlot availabilitySlot;

	    
	    @OneToOne(mappedBy = "appointment", cascade = CascadeType.ALL, orphanRemoval = true)
	    private Payment payment;

	    
	  
		public Payment getPayment() {
			return payment;
		}

		public void setPayment(Payment payment) {
			this.payment = payment;
		}

		public Long getId() {
			return id;
		}

		public void setId(Long id) {
			this.id = id;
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

		public LocalDate getAppointmentDate() {
			return appointmentDate;
		}

		public void setAppointmentDate(LocalDate appointmentDate) {
			this.appointmentDate = appointmentDate;
		}

		public LocalTime getAppointmentTime() {
			return appointmentTime;
		}

		public void setAppointmentTime(LocalTime appointmentTime) {
			this.appointmentTime = appointmentTime;
		}

		public AppointmentStatus getStatus() {
			return status;
		}

		public void setStatus(AppointmentStatus status) {
			this.status = status;
		}

		public LocalDateTime getCreatedAt() {
			return createdAt;
		}

		public void setCreatedAt(LocalDateTime createdAt) {
			this.createdAt = createdAt;
		}

		public AvailabilitySlot getAvailabilitySlot() {
			return availabilitySlot;
		}

		public void setAvailabilitySlot(AvailabilitySlot availabilitySlot) {
			this.availabilitySlot = availabilitySlot;
		}

}
