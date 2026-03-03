package com.BookMyDoc.BookMyDoc.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.BookMyDoc.BookMyDoc.entity.Complaints;
import com.BookMyDoc.BookMyDoc.entity.User;
import com.BookMyDoc.BookMyDoc.enums.ComplaintStatus;
import com.BookMyDoc.BookMyDoc.repository.ComplaintRepository;
import com.BookMyDoc.BookMyDoc.repository.UserRepository;

@Service
public class ComplaintService {

    @Autowired private ComplaintRepository complaintRepository;
    @Autowired private UserRepository userRepository;

    // Submit a complaint with optional complainedAboutUserId
    public void submitComplaint(String email, String subject, String message, Long complainedAboutUserId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Complaints complaint = new Complaints();
        complaint.setRaisedBy(user);
        complaint.setSubject(subject);
        complaint.setMessage(message);
        complaint.setStatus(ComplaintStatus.OPEN);
        complaint.setCreatedAt(LocalDateTime.now());

        if (complainedAboutUserId != null) {
            User complainedAbout = userRepository.findById(complainedAboutUserId)
                    .orElse(null);
            complaint.setComplainedAbout(complainedAbout);
        }

        complaintRepository.save(complaint);
    }

    // Get all complaints for a specific user
    public List<Complaints> getComplaintsByUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return complaintRepository.findByRaisedByOrderByCreatedAtDesc(user);
    }

    // Admin: Get all complaints
    public List<Complaints> getAllComplaints() {
        return complaintRepository.findAllByOrderByCreatedAtDesc();
    }

    // Admin: Resolve a complaint with a reply
    public void resolveComplaint(Long complaintId, String adminReply) {
        Complaints complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
        complaint.setStatus(ComplaintStatus.RESOLVED);
        complaint.setAdminReply(adminReply);
        complaint.setResolvedAt(LocalDateTime.now());
        complaintRepository.save(complaint);
    }
}