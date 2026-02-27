package com.BookMyDoc.BookMyDoc.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.BookMyDoc.BookMyDoc.entity.DoctorDetails;
import com.BookMyDoc.BookMyDoc.entity.User;
import com.BookMyDoc.BookMyDoc.enums.AccountStatus;
import com.BookMyDoc.BookMyDoc.enums.UserRole;
import com.BookMyDoc.BookMyDoc.repository.UserRepository;
import com.BookMyDoc.BookMyDoc.repository.DoctorDetailsRepository;

@Controller
@RequestMapping("/admin")
public class AdminController {

	private final UserRepository userRepository;
	private final DoctorDetailsRepository doctorDetailsRepository;

	public AdminController(UserRepository userRepository, DoctorDetailsRepository doctorDetailsRepository) {
		this.userRepository = userRepository;
		this.doctorDetailsRepository = doctorDetailsRepository;
	}

	
	
	//------------------------------------View Pending Doctors----------------------------------------
	@GetMapping("/pending_doctors")
	public String viewPendingDoctors(Model model) {
		List<DoctorDetails> pendingDoctors = doctorDetailsRepository
				.findByUser_StatusAndUser_Role(AccountStatus.PENDING, UserRole.DOCTOR);

		model.addAttribute("pendingDoctors", pendingDoctors);
		return "admin/pending_doctors";	

	}

	//-------------------------------Approve Doctor-----------------------------------------------
	@PostMapping("/approve_doctor/{id}")
	public String approveDoctor(@PathVariable Long id) {
		User doctor = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Doctor not found"));
		doctor.setStatus(AccountStatus.APPROVED);
		userRepository.save(doctor);
		return "redirect:/admin/pending_doctors";
	}

	// --------------------------------Reject Doctor--------------------------------------------------
	@PostMapping("/reject_doctor/{id}")
	public String rejectDoctor(@PathVariable Long id) {
		User doctor = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Doctor not found"));
		doctor.setStatus(AccountStatus.REJECTED); // If you add a REJECTED status
		userRepository.save(doctor);
		return "redirect:/admin/pending_doctors";
	}
	
	
	
	
	
	
	//------------------------------------List Admin All Doctors----------------------------------------------
	
	@GetMapping("/doctors")
	public String viewApprovedDoctors(Model model) {

	    List<DoctorDetails> doctors =
	            doctorDetailsRepository
	                    .findByUser_RoleAndUser_Status(
	                            UserRole.DOCTOR,
	                            AccountStatus.APPROVED);

	    model.addAttribute("doctors", doctors);

	    return "admin/viewDoctors";
	}
	
	
	//--------------------------------List All Patients----------------------------------
	
	
	
	@GetMapping("/patients")
	public String viewAllPatients(Model model) {

	    List<User> patients = userRepository.findByRole(UserRole.PATIENT);

	    model.addAttribute("patients", patients);

	    return "admin/viewPatients";
	}

	
	
	
	
	
	
	
}
