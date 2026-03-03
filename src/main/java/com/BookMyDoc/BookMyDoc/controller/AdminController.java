//package com.BookMyDoc.BookMyDoc.controller;
//
//import java.math.BigDecimal;
//import java.util.List;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
//import com.BookMyDoc.BookMyDoc.entity.Appointment;
//import com.BookMyDoc.BookMyDoc.entity.DoctorDetails;
//import com.BookMyDoc.BookMyDoc.entity.Payment;
//import com.BookMyDoc.BookMyDoc.entity.User;
//import com.BookMyDoc.BookMyDoc.enums.AccountStatus;
//import com.BookMyDoc.BookMyDoc.enums.AppointmentStatus;
//import com.BookMyDoc.BookMyDoc.enums.PaymentStatus;
//import com.BookMyDoc.BookMyDoc.enums.UserRole;
//import com.BookMyDoc.BookMyDoc.repository.AppointmentRepository;
//import com.BookMyDoc.BookMyDoc.repository.DoctorDetailsRepository;
//import com.BookMyDoc.BookMyDoc.repository.PaymentRepository;
//import com.BookMyDoc.BookMyDoc.repository.UserRepository;
//import com.BookMyDoc.BookMyDoc.service.AppointmentService;
//
//@Controller
//@RequestMapping("/admin")
//public class AdminController {
//
//	private final UserRepository userRepository;
//	private final DoctorDetailsRepository doctorDetailsRepository;
//	@Autowired
//	private AppointmentService appointmentService;
//	@Autowired
//	private AppointmentRepository appointmentRepository;
//	
//	@Autowired
//	private PaymentRepository paymentRepository;
//
//	public AdminController(UserRepository userRepository, DoctorDetailsRepository doctorDetailsRepository) {
//		this.userRepository = userRepository;
//		this.doctorDetailsRepository = doctorDetailsRepository;
//	}
//
//	
//	
//	//------------------------------------View Pending Doctors----------------------------------------
//	@GetMapping("/pending_doctors")
//	public String viewPendingDoctors(Model model) {
//		List<DoctorDetails> pendingDoctors = doctorDetailsRepository
//				.findByUser_StatusAndUser_Role(AccountStatus.PENDING, UserRole.DOCTOR);
//
//		model.addAttribute("pendingDoctors", pendingDoctors);
//		return "admin/pending_doctors";	
//
//	}
//
//	//-------------------------------Approve Doctor-----------------------------------------------
//	@PostMapping("/approve_doctor/{id}")
//	public String approveDoctor(@PathVariable Long id) {
//		User doctor = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Doctor not found"));
//		doctor.setStatus(AccountStatus.APPROVED);
//		userRepository.save(doctor);
//		return "redirect:/admin/pending_doctors";
//	}
//
//	// --------------------------------Reject Doctor--------------------------------------------------
//	@PostMapping("/reject_doctor/{id}")
//	public String rejectDoctor(@PathVariable Long id) {
//		User doctor = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Doctor not found"));
//		doctor.setStatus(AccountStatus.REJECTED); // If you add a REJECTED status
//		userRepository.save(doctor);
//		return "redirect:/admin/pending_doctors";
//	}
//	
//	
//	@GetMapping("/rejected_doctors")
//	public String viewRejectedDoctors(Model model) {
//	    List<DoctorDetails> rejectedDoctors = doctorDetailsRepository
//	            .findByUser_StatusAndUser_Role(AccountStatus.REJECTED, UserRole.DOCTOR);
//	    model.addAttribute("rejectedDoctors", rejectedDoctors);
//	    return "admin/rejected_doctors";
//	}
//
//	@PostMapping("/reapprove_doctor/{id}")
//	public String reapproveDoctor(@PathVariable Long id) {
//	    User doctor = userRepository.findById(id)
//	            .orElseThrow(() -> new RuntimeException("Doctor not found"));
//	    doctor.setStatus(AccountStatus.APPROVED);
//	    userRepository.save(doctor);
//	    return "redirect:/admin/rejected_doctors";
//	}
//	
//	
//	
//	//------------------------------------List Admin All Doctors----------------------------------------------
//	
//	@GetMapping("/doctors")
//	public String viewApprovedDoctors(Model model) {
//
//	    List<DoctorDetails> doctors =
//	            doctorDetailsRepository
//	                    .findByUser_RoleAndUser_Status(
//	                            UserRole.DOCTOR,
//	                            AccountStatus.APPROVED);
//
//	    model.addAttribute("doctors", doctors);
//
//	    return "admin/viewDoctors";
//	}
//	
//	
//	//--------------------------------List All Patients----------------------------------
//	
//	
//	
//	@GetMapping("/patients")
//	public String viewAllPatients(Model model) {
//
//	    List<User> patients = userRepository.findByRole(UserRole.PATIENT);
//
//	    model.addAttribute("patients", patients);
//
//	    return "admin/viewPatients";
//	}
//
//	
////	================================Suspend Doctors======================================
//	
//	
//	@PostMapping("/suspend_doctor/{id}")
//	public String suspendDoctor(@PathVariable Long id) {
//	    User user = userRepository.findById(id)
//	            .orElseThrow(() -> new RuntimeException("Doctor not found"));
//	    user.setStatus(AccountStatus.SUSPENDED);
//	    userRepository.save(user);
//	    
//	    // Get doctor_details id, not user id
//	    DoctorDetails doctor = doctorDetailsRepository.findByUser_Email(user.getEmail());
//	    appointmentService.cancelAllFutureAppointmentsByDoctor(doctor.getId());
//	    
//	    return "redirect:/admin/doctors";
//	}
//
//	@GetMapping("/suspended_doctors")
//	public String viewSuspendedDoctors(Model model) {
//	    List<DoctorDetails> suspendedDoctors = doctorDetailsRepository
//	            .findByUser_StatusAndUser_Role(AccountStatus.SUSPENDED, UserRole.DOCTOR);
//	    model.addAttribute("suspendedDoctors", suspendedDoctors);
//	    return "admin/suspended_doctors";
//	}
//
//	@PostMapping("/unsuspend_doctor/{id}")
//	public String unsuspendDoctor(@PathVariable Long id) {
//	    User doctor = userRepository.findById(id)
//	            .orElseThrow(() -> new RuntimeException("Doctor not found"));
//	    doctor.setStatus(AccountStatus.APPROVED);
//	    userRepository.save(doctor);
//	    return "redirect:/admin/suspended_doctors";
//	}
//	
//	
//	
////	+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++END+++++++++++++++++++++++++++++++++++++=
//	
////	===============================Admin View AppointmentS+++++++++++++++++++++++++++++++++++++++++++++++++++++
//	
//	@GetMapping("/appointments")
//	public String viewAllAppointments(@RequestParam(required = false) String filter, Model model) {
//	    List<Appointment> appointments;
//
//	    if (filter != null && !filter.isEmpty()) {
//	        appointments = appointmentRepository.findByStatusOrderByAppointmentDateDescAppointmentTimeDesc(AppointmentStatus.valueOf(filter));
//	    } else {
//	        appointments = appointmentRepository.findAllByOrderByAppointmentDateDescAppointmentTimeDesc();
//	    }
//
//	    model.addAttribute("appointments", appointments);
//	    model.addAttribute("filter", filter);
//	    return "admin/appointments";
//	}
//	
//	
//	
////	++++++++++++++++++++++++++++++++++ADMIN EARNINGS+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++\
//	
//	
//	
//	@GetMapping("/earnings")
//	public String viewEarnings(Model model) {
//	    List<Payment> payments = paymentRepository.findAll();
//	    
//	    BigDecimal totalEarnings = payments.stream()
//	            .filter(p -> p.getStatus() == PaymentStatus.SUCCESS)
//	            .map(Payment::getAdminShare)
//	            .reduce(BigDecimal.ZERO, BigDecimal::add);
//	    
//	    model.addAttribute("payments", payments);
//	    model.addAttribute("totalEarnings", totalEarnings);
//	    return "admin/earnings";
//	}
//	
//}




package com.BookMyDoc.BookMyDoc.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.BookMyDoc.BookMyDoc.entity.Appointment;
import com.BookMyDoc.BookMyDoc.entity.DoctorDetails;
import com.BookMyDoc.BookMyDoc.entity.Payment;
import com.BookMyDoc.BookMyDoc.entity.User;
import com.BookMyDoc.BookMyDoc.enums.AccountStatus;
import com.BookMyDoc.BookMyDoc.enums.AppointmentStatus;
import com.BookMyDoc.BookMyDoc.enums.ComplaintStatus;
import com.BookMyDoc.BookMyDoc.enums.PaymentStatus;
import com.BookMyDoc.BookMyDoc.enums.UserRole;
import com.BookMyDoc.BookMyDoc.repository.AppointmentRepository;
import com.BookMyDoc.BookMyDoc.repository.ComplaintRepository;
import com.BookMyDoc.BookMyDoc.repository.DoctorDetailsRepository;
import com.BookMyDoc.BookMyDoc.repository.PaymentRepository;
import com.BookMyDoc.BookMyDoc.repository.UserRepository;
import com.BookMyDoc.BookMyDoc.service.AppointmentService;

@Controller
@RequestMapping("/admin")
public class AdminController {

	private final UserRepository userRepository;
	private final DoctorDetailsRepository doctorDetailsRepository;

	@Autowired
	private AppointmentService appointmentService;

	@Autowired
	private AppointmentRepository appointmentRepository;

	@Autowired
	private PaymentRepository paymentRepository;

	@Autowired
	private ComplaintRepository complaintRepository;

	public AdminController(UserRepository userRepository, DoctorDetailsRepository doctorDetailsRepository) {
		this.userRepository = userRepository;
		this.doctorDetailsRepository = doctorDetailsRepository;
	}


	// ─── Dashboard ────────────────────────────────────────────────────────────

	@GetMapping("/dashboard")
	public String dashboard(Model model) {

		// Doctors
		long totalDoctors = doctorDetailsRepository.findByUser_RoleAndUser_Status(UserRole.DOCTOR, AccountStatus.APPROVED).size();
		long pendingDoctors = doctorDetailsRepository.findByUser_StatusAndUser_Role(AccountStatus.PENDING, UserRole.DOCTOR).size();
		long suspendedDoctors = doctorDetailsRepository.findByUser_StatusAndUser_Role(AccountStatus.SUSPENDED, UserRole.DOCTOR).size();

		// Patients
		long totalPatients = userRepository.findByRole(UserRole.PATIENT).size();

		// Appointments
		long totalAppointments = appointmentRepository.count();
		long completedAppointments = appointmentRepository
				.findByStatusOrderByAppointmentDateDescAppointmentTimeDesc(AppointmentStatus.COMPLETED).size();

		// Earnings
		List<Payment> payments = paymentRepository.findAll();
		BigDecimal totalEarnings = payments.stream()
				.filter(p -> p.getStatus() == PaymentStatus.SUCCESS)
				.map(Payment::getAdminShare)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		// Complaints
		long openComplaints = complaintRepository.findByStatusOrderByCreatedAtDesc(ComplaintStatus.OPEN).size();

		model.addAttribute("totalDoctors", totalDoctors);
		model.addAttribute("pendingDoctors", pendingDoctors);
		model.addAttribute("suspendedDoctors", suspendedDoctors);
		model.addAttribute("totalPatients", totalPatients);
		model.addAttribute("totalAppointments", totalAppointments);
		model.addAttribute("completedAppointments", completedAppointments);
		model.addAttribute("totalEarnings", totalEarnings);
		model.addAttribute("openComplaints", openComplaints);

		return "admin/admin_dashboard";
	}


	// ─── Pending Doctors ──────────────────────────────────────────────────────

	@GetMapping("/pending_doctors")
	public String viewPendingDoctors(Model model) {
		List<DoctorDetails> pendingDoctors = doctorDetailsRepository
				.findByUser_StatusAndUser_Role(AccountStatus.PENDING, UserRole.DOCTOR);
		model.addAttribute("pendingDoctors", pendingDoctors);
		return "admin/pending_doctors";
	}

	@PostMapping("/approve_doctor/{id}")
	public String approveDoctor(@PathVariable Long id) {
		User doctor = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Doctor not found"));
		doctor.setStatus(AccountStatus.APPROVED);
		userRepository.save(doctor);
		return "redirect:/admin/pending_doctors";
	}

	@PostMapping("/reject_doctor/{id}")
	public String rejectDoctor(@PathVariable Long id) {
		User doctor = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Doctor not found"));
		doctor.setStatus(AccountStatus.REJECTED);
		userRepository.save(doctor);
		return "redirect:/admin/pending_doctors";
	}

	@GetMapping("/rejected_doctors")
	public String viewRejectedDoctors(Model model) {
		List<DoctorDetails> rejectedDoctors = doctorDetailsRepository
				.findByUser_StatusAndUser_Role(AccountStatus.REJECTED, UserRole.DOCTOR);
		model.addAttribute("rejectedDoctors", rejectedDoctors);
		return "admin/rejected_doctors";
	}

	@PostMapping("/reapprove_doctor/{id}")
	public String reapproveDoctor(@PathVariable Long id) {
		User doctor = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Doctor not found"));
		doctor.setStatus(AccountStatus.APPROVED);
		userRepository.save(doctor);
		return "redirect:/admin/rejected_doctors";
	}


	// ─── All Doctors ─────────────────────────────────────────────────────────

	@GetMapping("/doctors")
	public String viewApprovedDoctors(Model model) {
		List<DoctorDetails> doctors = doctorDetailsRepository
				.findByUser_RoleAndUser_Status(UserRole.DOCTOR, AccountStatus.APPROVED);
		model.addAttribute("doctors", doctors);
		return "admin/viewDoctors";
	}


	// ─── All Patients ─────────────────────────────────────────────────────────

	@GetMapping("/patients")
	public String viewAllPatients(Model model) {
		List<User> patients = userRepository.findByRole(UserRole.PATIENT);
		model.addAttribute("patients", patients);
		return "admin/viewPatients";
	}


	// ─── Suspend / Unsuspend ──────────────────────────────────────────────────

	@PostMapping("/suspend_doctor/{id}")
	public String suspendDoctor(@PathVariable Long id) {
		User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Doctor not found"));
		user.setStatus(AccountStatus.SUSPENDED);
		userRepository.save(user);
		DoctorDetails doctor = doctorDetailsRepository.findByUser_Email(user.getEmail());
		appointmentService.cancelAllFutureAppointmentsByDoctor(doctor.getId());
		return "redirect:/admin/doctors";
	}

	@GetMapping("/suspended_doctors")
	public String viewSuspendedDoctors(Model model) {
		List<DoctorDetails> suspendedDoctors = doctorDetailsRepository
				.findByUser_StatusAndUser_Role(AccountStatus.SUSPENDED, UserRole.DOCTOR);
		model.addAttribute("suspendedDoctors", suspendedDoctors);
		return "admin/suspended_doctors";
	}

	@PostMapping("/unsuspend_doctor/{id}")
	public String unsuspendDoctor(@PathVariable Long id) {
		User doctor = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Doctor not found"));
		doctor.setStatus(AccountStatus.APPROVED);
		userRepository.save(doctor);
		return "redirect:/admin/suspended_doctors";
	}


	// ─── Appointments ─────────────────────────────────────────────────────────

	@GetMapping("/appointments")
	public String viewAllAppointments(@RequestParam(required = false) String filter, Model model) {
		List<Appointment> appointments;
		if (filter != null && !filter.isEmpty()) {
			appointments = appointmentRepository.findByStatusOrderByAppointmentDateDescAppointmentTimeDesc(AppointmentStatus.valueOf(filter));
		} else {
			appointments = appointmentRepository.findAllByOrderByAppointmentDateDescAppointmentTimeDesc();
		}
		model.addAttribute("appointments", appointments);
		model.addAttribute("filter", filter);
		return "admin/appointments";
	}


	// ─── Earnings ─────────────────────────────────────────────────────────────

	@GetMapping("/earnings")
	public String viewEarnings(Model model) {
		List<Payment> payments = paymentRepository.findAll();
		BigDecimal totalEarnings = payments.stream()
				.filter(p -> p.getStatus() == PaymentStatus.SUCCESS)
				.map(Payment::getAdminShare)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		model.addAttribute("payments", payments);
		model.addAttribute("totalEarnings", totalEarnings);
		return "admin/earnings";
	}
}

