package com.BookMyDoc.BookMyDoc.controller;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.BookMyDoc.BookMyDoc.entity.Appointment;
import com.BookMyDoc.BookMyDoc.entity.DoctorDetails;
import com.BookMyDoc.BookMyDoc.entity.User;
import com.BookMyDoc.BookMyDoc.repository.AppointmentRepository;
import com.BookMyDoc.BookMyDoc.repository.DoctorDetailsRepository;
import com.BookMyDoc.BookMyDoc.repository.UserRepository;
import com.BookMyDoc.BookMyDoc.service.ComplaintService;
import com.BookMyDoc.BookMyDoc.service.DoctorService;
import com.BookMyDoc.BookMyDoc.service.PatientService;

@Controller
public class ComplaintController {

    @Autowired private ComplaintService complaintService;
    @Autowired private UserRepository userRepository;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private DoctorDetailsRepository doctorDetailsRepository;
    @Autowired private PatientService patientService;
    @Autowired private DoctorService doctorService;

    // ─── PATIENT ──────────────────────────────────────────────────────────────

    @GetMapping("/patient/complaints")
    public String patientComplaintsPage(Model model, Principal principal) {
        model.addAttribute("complaints", complaintService.getComplaintsByUser(principal.getName()));

        // Doctors the patient has had appointments with
        User patient = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Appointment> appointments = appointmentRepository.findByPatient(patient);
        List<DoctorDetails> doctors = appointments.stream()
                .map(Appointment::getDoctor)
                .distinct()
                .collect(Collectors.toList());
        model.addAttribute("doctors", doctors);

        return "patient/complaints";
    }

    @PostMapping("/patient/complaints/submit")
    public String patientSubmitComplaint(@RequestParam String subject,
                                          @RequestParam String message,
                                          @RequestParam(required = false) Long complainedAboutUserId,
                                          Principal principal,
                                          RedirectAttributes redirectAttributes) {
        complaintService.submitComplaint(principal.getName(), subject, message, complainedAboutUserId);
        redirectAttributes.addFlashAttribute("success", "Complaint submitted successfully!");
        return "redirect:/patient/complaints";
    }

    // ─── DOCTOR ───────────────────────────────────────────────────────────────

    @GetMapping("/doctor/complaints")
    public String doctorComplaintsPage(Model model, Principal principal) {
        model.addAttribute("complaints", complaintService.getComplaintsByUser(principal.getName()));

        // Patients the doctor has had appointments with
        DoctorDetails doctor = doctorService.getDoctorByEmail(principal.getName());
        List<Appointment> appointments = appointmentRepository.findByDoctor(doctor);
        List<User> patients = appointments.stream()
                .map(Appointment::getPatient)
                .distinct()
                .collect(Collectors.toList());
        model.addAttribute("patients", patients);

        return "doctor/complaints";
    }

    @PostMapping("/doctor/complaints/submit")
    public String doctorSubmitComplaint(@RequestParam String subject,
                                         @RequestParam String message,
                                         @RequestParam(required = false) Long complainedAboutUserId,
                                         Principal principal,
                                         RedirectAttributes redirectAttributes) {
        complaintService.submitComplaint(principal.getName(), subject, message, complainedAboutUserId);
        redirectAttributes.addFlashAttribute("success", "Complaint submitted successfully!");
        return "redirect:/doctor/complaints";
    }

    // ─── ADMIN ────────────────────────────────────────────────────────────────

    @GetMapping("/admin/complaints")
    public String adminViewComplaints(Model model) {
        model.addAttribute("complaints", complaintService.getAllComplaints());
        return "admin/admin_complaints";
    }

    @PostMapping("/admin/complaints/resolve/{id}")
    public String resolveComplaint(@PathVariable Long id,
                                    @RequestParam String adminReply,
                                    RedirectAttributes redirectAttributes) {
        complaintService.resolveComplaint(id, adminReply);
        redirectAttributes.addFlashAttribute("success", "Complaint resolved successfully!");
        return "redirect:/admin/complaints";
    }
}