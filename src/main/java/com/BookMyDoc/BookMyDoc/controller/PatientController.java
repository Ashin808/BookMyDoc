package com.BookMyDoc.BookMyDoc.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.BookMyDoc.BookMyDoc.entity.Appointment;
import com.BookMyDoc.BookMyDoc.entity.AvailabilitySlot;
import com.BookMyDoc.BookMyDoc.entity.DoctorDetails;
import com.BookMyDoc.BookMyDoc.entity.PatientDetails;
import com.BookMyDoc.BookMyDoc.enums.AccountStatus;
import com.BookMyDoc.BookMyDoc.repository.AvailabilitySlotRepository;
import com.BookMyDoc.BookMyDoc.repository.DoctorDetailsRepository;
import com.BookMyDoc.BookMyDoc.service.AppointmentService;
import com.BookMyDoc.BookMyDoc.service.PatientService;

import java.time.LocalDate;

@Controller
@RequestMapping("/patient")
public class PatientController {

    @Autowired private PatientService patientService;
    @Autowired private AppointmentService appointmentService;
    @Autowired private DoctorDetailsRepository doctorDetailsRepository;
    @Autowired private AvailabilitySlotRepository availabilitySlotRepository;

    // ─── Profile ─────────────────────────────────────────────────────────────

    @GetMapping("/add-info")
    public String showAddInfoForm(Model model) {
        model.addAttribute("patientDetails", new PatientDetails());
        return "patient/patient_add_info";
    }

    @PostMapping("/add-info")
    public String savePatientInfo(@ModelAttribute PatientDetails patientDetails, Authentication auth) {
        patientService.savePatientInfoForUser(patientDetails, auth.getName());
        return "redirect:/patient/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "patient/patient_dashboard";
    }

    @GetMapping("/profile")
    public String viewProfile(Model model, Principal principal) {
        model.addAttribute("patient", patientService.getPatientProfile(principal.getName()));
        return "patient/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute PatientDetails patientDetails) {
        patientService.updateProfile(patientDetails);
        return "redirect:/patient/profile";
    }

    @GetMapping("/profile/change_password")
    public String showChangePasswordPage() {
        return "patient/change_password";
    }

    @PostMapping("/profile/change_password")
    public String changePassword(Principal principal,
                                 @RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 RedirectAttributes redirectAttributes) {
        try {
            patientService.changePassword(principal.getName(), oldPassword, newPassword);
            redirectAttributes.addFlashAttribute("success", "Password changed successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/patient/profile";
    }

    // ─── View Doctors ─────────────────────────────────────────────────────────

    @GetMapping("/viewDoctors")
    public String viewDoctors(Model model) {
        model.addAttribute("doctors",
                doctorDetailsRepository.findByUser_Status(AccountStatus.APPROVED));
        return "patient/viewDoctors";
    }

    // ─── Doctor Profile ───────────────────────────────────────────────────────

    @GetMapping("/doctor/{id}")
    public String viewDoctorProfile(@PathVariable Long id, Model model, Principal principal) {
        DoctorDetails doctor = doctorDetailsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        model.addAttribute("doctor", doctor);
        model.addAttribute("slotsByDate",
                appointmentService.getFilteredSlotsForDoctor(id));
        model.addAttribute("myBookedSlotIds",
                appointmentService.getMyBookedSlotIds(id, principal.getName()));

        return "patient/doctor_profile";
    }

    @GetMapping("/doctor/{doctorId}/slots")
    @ResponseBody
    public List<AvailabilitySlot> getSlotsByDate(@PathVariable Long doctorId,
                                                  @RequestParam String date) {
        return availabilitySlotRepository
                .findByDoctor_IdAndSlotDateOrderByStartTimeAsc(doctorId, LocalDate.parse(date));
    }

    // ─── Booking ──────────────────────────────────────────────────────────────

    @PostMapping("/book/{slotId}")
    public String bookAppointment(@PathVariable Long slotId, Principal principal) {
        appointmentService.bookAppointment(slotId, principal.getName());
        return "redirect:/patient/pay/" + slotId;
    }

    @GetMapping("/pay/{slotId}")
    public String showPaymentPage(@PathVariable Long slotId, Model model) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found"));
        model.addAttribute("slot", slot);
        model.addAttribute("doctor", slot.getDoctor());
        model.addAttribute("fee", slot.getDoctor().getConsultationFee());
        return "patient/payment";
    }

    @PostMapping("/confirmPayment/{slotId}")
    public String confirmPayment(@PathVariable Long slotId, Principal principal) {
        Long doctorId = appointmentService.confirmPayment(slotId, principal.getName());
        return "redirect:/patient/doctor/" + doctorId;
    }

    // ─── Cancel ───────────────────────────────────────────────────────────────

    @PostMapping("/cancel/{slotId}")
    public String cancelAppointment(@PathVariable Long slotId,
                                    @RequestParam(defaultValue = "doctor") String from,
                                    Principal principal) {
        Long doctorId = appointmentService.cancelAppointment(slotId, principal.getName());
        if ("myappointments".equals(from)) {
            return "redirect:/patient/my-appointments";
        }
        return "redirect:/patient/doctor/" + doctorId;
    }

    // ─── My Appointments ──────────────────────────────────────────────────────

    @GetMapping("/my_appointments")
    public String myAppointments(Model model, Principal principal) {
        Map<LocalDate, List<Appointment>> grouped =
                appointmentService.getMyAppointmentsGroupedByDate(principal.getName());
        model.addAttribute("appointmentsByDate", grouped);
        return "patient/my_appointments";
    }

    // ─── Reschedule ───────────────────────────────────────────────────────────

    @PostMapping("/reschedule/{slotId}")
    public String rescheduleAppointment(@PathVariable Long slotId,
                                        @RequestParam(defaultValue = "doctor") String from,
                                        Principal principal) {
        Long doctorId = appointmentService.rescheduleAppointment(slotId, principal.getName());
        return "redirect:/patient/doctor/" + doctorId; // always goes to doctor to pick new slot
    }
}