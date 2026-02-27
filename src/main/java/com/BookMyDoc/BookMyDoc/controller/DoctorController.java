package com.BookMyDoc.BookMyDoc.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.BookMyDoc.BookMyDoc.entity.AvailabilitySlot;
import com.BookMyDoc.BookMyDoc.entity.DoctorDetails;
import com.BookMyDoc.BookMyDoc.service.AvailabilitySlotService;
import com.BookMyDoc.BookMyDoc.service.DoctorService;

@Controller
@RequestMapping("/doctor")
public class DoctorController {

	@Autowired
	private DoctorService doctorService;

	@Autowired
	private AvailabilitySlotService availabilityService;

	// ✅ Dashboard
	@GetMapping("/dashboard")
	public String dashboard() {
		return "doctor/doctor_dashboard";
	}

	// ✅ View Profile
	@GetMapping("/doctor_profile")
	public String viewProfile(Model model, Principal principal) {
		DoctorDetails doctor = doctorService.getDoctorByEmail(principal.getName());

		model.addAttribute("doctor", doctor);
		return "doctor/doctor_profile";
	}

	// ✅ Update Profile
	@PostMapping("/doctor_profile/update")
	public String updateProfile(@ModelAttribute DoctorDetails doctor, RedirectAttributes redirectAttributes) {

		doctorService.updateDoctorProfile(doctor);
		redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
		return "redirect:/doctor/doctor_profile";
	}

	// ✅ Change Password Page
	@GetMapping("/doctor_profile/change_password")
	public String changePasswordPage() {
		return "doctor/change_password";
	}

	// ✅ Change Password Logic
	@PostMapping("/doctor_profile/change_password")
	public String changePassword(@RequestParam String oldPassword, @RequestParam String newPassword,
			Principal principal, RedirectAttributes redirectAttributes) {

		boolean changed = doctorService.changePassword(principal.getName(), oldPassword, newPassword);

		if (changed) {
			redirectAttributes.addFlashAttribute("success", "Password changed successfully!");
		} else {
			redirectAttributes.addFlashAttribute("error", "Old password is incorrect!");
		}

		return "redirect:/doctor/doctor_profile";
	}

	
	
	
	
	
	
	
	
	
	
	
	
	// ==============================================SLOT AVAILABILY===========================================

	
	
	
	
	
	
	
	@PostMapping("/availability/add")
	public String addAvailability(@RequestParam String date, @RequestParam String startTime,
			@RequestParam String endTime, @RequestParam int duration, Principal principal,
			RedirectAttributes redirectAttributes) {

		availabilityService.createAvailability(principal.getName(), LocalDate.parse(date), LocalTime.parse(startTime),
				LocalTime.parse(endTime), duration);

		redirectAttributes.addFlashAttribute("success", "Availability created successfully!");

		return "redirect:/doctor/availability";
	}
	
	
	
	
//	@GetMapping("/availability")
//	public String viewAvailability(Model model, Principal principal) {
//
//	    DoctorDetails doctor = doctorService.getDoctorByEmail(principal.getName());
//
//	    List<AvailabilitySlot> slots = availabilityService.getSlotsByDoctor(doctor.getId());
//
//	    model.addAttribute("slots", slots);
//
//	    return "doctor/availability";
//	}
	@GetMapping("/availability")
	public String viewAvailability(Model model, Principal principal) {

	    DoctorDetails doctor = doctorService.getDoctorByEmail(principal.getName());

	    List<AvailabilitySlot> slots =
	            availabilityService.getSlotsByDoctorAndDateRange(
	                    doctor.getId(),
	                    LocalDate.now(),
	                    LocalDate.now().plusDays(6)
	            );

	    // Sort by date ascending (today first)
	    Map<LocalDate, List<AvailabilitySlot>> slotsByDate =
	            slots.stream()
	                 .sorted((a, b) -> a.getSlotDate().compareTo(b.getSlotDate()))
	                 .collect(Collectors.groupingBy(
	                         AvailabilitySlot::getSlotDate,
	                         LinkedHashMap::new,
	                         Collectors.toList()
	                 ));

	    model.addAttribute("slotsByDate", slotsByDate);

	    return "doctor/availability";
	}

	
	
	@PostMapping("/availability/unblock")
	public String unblockAvailability(@RequestParam String date,
	                                  Principal principal,
	                                  RedirectAttributes redirectAttributes) {

	    DoctorDetails doctor = doctorService.getDoctorByEmail(principal.getName());

	    availabilityService.unblockDay(doctor.getId(), LocalDate.parse(date));

	    redirectAttributes.addFlashAttribute("success", "Day unblocked successfully!");
	    return "redirect:/doctor/availability";
	}
	
	
	@PostMapping("/availability/block-slot")
	public String blockSlot(@RequestParam Long slotId,
	                        RedirectAttributes redirectAttributes) {

	    availabilityService.blockSlot(slotId);

	    redirectAttributes.addFlashAttribute("success", "Slot blocked successfully!");
	    return "redirect:/doctor/availability";
	}

	
	@PostMapping("/availability/unblock-slot")
	public String unblockSlot(@RequestParam Long slotId,
	                          RedirectAttributes redirectAttributes) {

	    availabilityService.unblockSlot(slotId);

	    redirectAttributes.addFlashAttribute("success", "Slot unblocked successfully!");
	    return "redirect:/doctor/availability";
	}




	// =========================================End=======================================================

	
	
	
	
	
	//==++++++++++++++++++++++++++++++++++++++++++SLOT FOR NEXT & DAYS +++++++++++++++++++++++++++++++++++++++++
	
	@PostMapping("/availability/block")
	public String blockAvailability(@RequestParam String date, Principal principal,
	                                RedirectAttributes redirectAttributes) {
	    DoctorDetails doctor = doctorService.getDoctorByEmail(principal.getName());
	    availabilityService.blockDay(doctor.getId(), LocalDate.parse(date));
	    redirectAttributes.addFlashAttribute("success", "Slots blocked successfully!");
	    return "redirect:/doctor/availability";
	}

	@PostMapping("/availability/generate7days")
	public String generateNext7Days(Principal principal, RedirectAttributes redirectAttributes) {
	    availabilityService.createSlotsForNext7Days(principal.getName(), 30, LocalTime.of(9,0), LocalTime.of(17,0));
	    redirectAttributes.addFlashAttribute("success", "7-day slots generated successfully!");
	    return "redirect:/doctor/availability";
	}
//========================================================END===========================================================
}
