package com.BookMyDoc.BookMyDoc.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.BookMyDoc.BookMyDoc.entity.DoctorDetails;
import com.BookMyDoc.BookMyDoc.entity.User;
import com.BookMyDoc.BookMyDoc.repository.DoctorDetailsRepository;
import com.BookMyDoc.BookMyDoc.repository.UserRepository;

@Service
public class DoctorService {

	@Autowired
	private DoctorDetailsRepository doctorRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	
	public DoctorDetails getDoctorByEmail(String email) {
		return doctorRepository.findByUser_Email(email);
	}

	
	public void updateDoctorProfile(DoctorDetails doctor) {

		DoctorDetails existingDoctor = doctorRepository.findById(doctor.getId()).orElseThrow();

		
		existingDoctor.getUser().setName(doctor.getUser().getName());

		
		existingDoctor.setSpecialization(doctor.getSpecialization());

		existingDoctor.setExperience(doctor.getExperience());

		doctorRepository.save(existingDoctor);
	}

	
	public boolean changePassword(String email, String oldPassword, String newPassword) {

		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

		if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
			return false;
		}

		user.setPassword(passwordEncoder.encode(newPassword));
		userRepository.save(user);

		return true;
	}

}
