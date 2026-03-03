package com.BookMyDoc.BookMyDoc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.BookMyDoc.BookMyDoc.entity.Appointment;
import com.BookMyDoc.BookMyDoc.entity.AvailabilitySlot;
import com.BookMyDoc.BookMyDoc.entity.DoctorDetails;
import com.BookMyDoc.BookMyDoc.entity.Payment;
import com.BookMyDoc.BookMyDoc.entity.User;
import com.BookMyDoc.BookMyDoc.enums.AppointmentStatus;
import com.BookMyDoc.BookMyDoc.enums.PaymentStatus;
import com.BookMyDoc.BookMyDoc.enums.SlotStatus;
import com.BookMyDoc.BookMyDoc.repository.AppointmentRepository;
import com.BookMyDoc.BookMyDoc.repository.AvailabilitySlotRepository;
import com.BookMyDoc.BookMyDoc.repository.DoctorDetailsRepository;
import com.BookMyDoc.BookMyDoc.repository.PaymentRepository;
import com.BookMyDoc.BookMyDoc.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private AvailabilitySlotRepository slotRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private DoctorDetailsRepository doctorDetailsRepository;

    // ─── Book: create appointment and redirect to payment ───────────────────
    @Transactional
    public Long bookAppointment(Long slotId, String patientEmail) {
        AvailabilitySlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found"));

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new RuntimeException("Slot already booked");
        }

        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(slot.getDoctor());
        appointment.setAvailabilitySlot(slot);
        appointment.setAppointmentDate(slot.getSlotDate());
        appointment.setAppointmentTime(slot.getStartTime());
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        appointmentRepository.save(appointment);

        return slotId; // redirect to payment page with slotId
    }

    // ─── Confirm Payment ─────────────────────────────────────────────────────
    @Transactional
    public Long confirmPayment(Long slotId, String patientEmail) {
        AvailabilitySlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found"));

        Appointment appointment = appointmentRepository
                .findByAvailabilitySlot_IdAndPatient_Email(slotId, patientEmail)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        Payment payment = new Payment();
        payment.setAppointment(appointment);
        payment.setTotalAmount(slot.getDoctor().getConsultationFee());

        BigDecimal adminShare = payment.getTotalAmount().multiply(BigDecimal.valueOf(0.10));
        payment.setAdminShare(adminShare);
        payment.setDoctorShare(payment.getTotalAmount().subtract(adminShare));
        payment.setStatus(PaymentStatus.SUCCESS);

        paymentRepository.save(payment);

        appointment.setPayment(payment);
        appointmentRepository.save(appointment);

        slot.setStatus(SlotStatus.BOOKED);
        slotRepository.save(slot);

        return slot.getDoctor().getId();
    }

    // ─── Cancel ──────────────────────────────────────────────────────────────
    @Transactional
    public Long cancelAppointment(Long slotId, String patientEmail) {
        Appointment appointment = appointmentRepository
                .findByAvailabilitySlot_IdAndPatient_Email(slotId, patientEmail)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        AvailabilitySlot slot = appointment.getAvailabilitySlot();
        Long doctorId = slot.getDoctor().getId();

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);

        slot.setStatus(SlotStatus.AVAILABLE);
        slotRepository.save(slot);

        return doctorId;
    }
    // ─── Doctor Profile: filtered slots + booked slot IDs ───────────────────
    public Map<LocalDate, List<AvailabilitySlot>> getFilteredSlotsForDoctor(Long doctorId) {
    	 List<AvailabilitySlot> slots = slotRepository.findByDoctorIdWithAppointmentAndPayment(doctorId);

        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        Map<LocalDate, List<AvailabilitySlot>> slotsByDate = slots.stream()
                .collect(Collectors.groupingBy(
                        AvailabilitySlot::getSlotDate,
                        LinkedHashMap::new,
                        Collectors.toList()));

        Map<LocalDate, List<AvailabilitySlot>> filtered = new LinkedHashMap<>();

        slotsByDate.forEach((date, slotList) -> {
            if (!date.isBefore(today)) {
                List<AvailabilitySlot> filteredList = slotList;
                if (date.equals(today)) {
                    filteredList = slotList.stream()
                            .filter(s -> s.getStartTime().isAfter(now))
                            .toList();
                }
                if (!filteredList.isEmpty()) {
                    filtered.put(date, filteredList);
                }
            }
        });

        return filtered;
    }

    public Set<Long> getMyBookedSlotIds(Long doctorId, String patientEmail) {
        return appointmentRepository
                .findByDoctor_IdAndPatient_Email(doctorId, patientEmail)
                .stream()
                .map(a -> a.getAvailabilitySlot().getId())
                .collect(Collectors.toSet());
    }

    // ─── My Appointments ─────────────────────────────────────────────────────
    public Map<LocalDate, List<Appointment>> getMyAppointmentsGroupedByDate(String patientEmail) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        List<Appointment> appointments = appointmentRepository.findByPatient(patient);

        return appointments.stream()
                .sorted((a, b) -> {
                    int dateCmp = b.getAppointmentDate().compareTo(a.getAppointmentDate());
                    if (dateCmp != 0) return dateCmp;
                    return b.getAppointmentTime().compareTo(a.getAppointmentTime());
                })
                .collect(Collectors.groupingBy(
                        Appointment::getAppointmentDate,
                        LinkedHashMap::new,
                        Collectors.toList()));
    }

    // ─── Reschedule: cancel old slot, return doctorId ────────────────────────
    
    @Transactional
    public Long rescheduleAppointment(Long slotId, String patientEmail) {
        Appointment appointment = appointmentRepository
                .findByAvailabilitySlot_IdAndPatient_Email(slotId, patientEmail)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        Long doctorId = appointment.getAvailabilitySlot().getDoctor().getId();

        AvailabilitySlot oldSlot = appointment.getAvailabilitySlot();
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);

        oldSlot.setStatus(SlotStatus.AVAILABLE);
        slotRepository.save(oldSlot);

        return doctorId;
    }
    
    
    
 // ─── Cancel by Doctor ─────────────────────────────────────────────────────
    @Transactional
    public void cancelAppointmentByDoctor(Long slotId, String doctorEmail) {
        AvailabilitySlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found"));

        Appointment appointment = slot.getAppointment();
        if (appointment == null) throw new RuntimeException("No appointment for this slot");

        // Mark payment as refunded if it exists
        if (appointment.getPayment() != null) {
            appointment.getPayment().setStatus(PaymentStatus.REFUNDED);
            paymentRepository.save(appointment.getPayment());
        }

        appointment.setStatus(AppointmentStatus.CANCELLED_BY_DOCTOR);
        appointmentRepository.save(appointment);

        slot.setStatus(SlotStatus.AVAILABLE);
        slotRepository.save(slot);
    }
    
    
 // ─── Doctor's Appointments grouped by date ───────────────────────────────
    public Map<LocalDate, List<Appointment>> getDoctorAppointmentsGroupedByDate(String doctorEmail) {
        DoctorDetails doctor = doctorDetailsRepository.findByUser_Email(doctorEmail);
        List<Appointment> appointments = appointmentRepository.findByDoctorIdWithDetails(doctor.getId());

        return appointments.stream()
                .sorted((a, b) -> {
                    int dateCmp = b.getAppointmentDate().compareTo(a.getAppointmentDate());
                    if (dateCmp != 0) return dateCmp;
                    return b.getAppointmentTime().compareTo(a.getAppointmentTime());
                })
                .collect(Collectors.groupingBy(
                        Appointment::getAppointmentDate,
                        LinkedHashMap::new,
                        Collectors.toList()));
    }
    
    public void cancelAllFutureAppointmentsByDoctor(Long doctorId) {
        List<Appointment> appointments = appointmentRepository
                .findByDoctor_IdAndStatusAndAppointmentDateGreaterThanEqual(
                        doctorId, AppointmentStatus.SCHEDULED, LocalDate.now());
        
        for (Appointment a : appointments) {
            a.setStatus(AppointmentStatus.CANCELLED_BY_DOCTOR);
            if (a.getPayment() != null) {
                a.getPayment().setStatus(PaymentStatus.REFUNDED);
            }
            a.getAvailabilitySlot().setStatus(SlotStatus.AVAILABLE);
        }
        appointmentRepository.saveAll(appointments);
    }
}