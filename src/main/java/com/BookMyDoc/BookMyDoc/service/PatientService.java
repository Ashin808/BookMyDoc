package com.BookMyDoc.BookMyDoc.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.BookMyDoc.BookMyDoc.entity.PatientDetails;
import com.BookMyDoc.BookMyDoc.entity.User;
import com.BookMyDoc.BookMyDoc.repository.PatientDetailsRepository;
import com.BookMyDoc.BookMyDoc.repository.UserRepository;



@Service
public class PatientService {

    @Autowired
    private PatientDetailsRepository patientDetailsRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

   
    public PatientDetails getPatientProfile(String email) {
        User user = userRepository.findByEmail(email)
                     .orElseThrow(() -> new RuntimeException("User not found"));
        return patientDetailsRepository.findByUser(user)
                     .orElseThrow(() -> new RuntimeException("Patient details not found"));
    }
    
    
    
 // Existing method
    public PatientDetails getPatientProfile(Long userId) {
        return patientDetailsRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Patient details not found"));
    }

    // New method to check if patient details exist
    public boolean patientExists(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return patientDetailsRepository.findByUserId(user.getId()).isPresent();
    }

    // Save patient details
    public void savePatientDetails(PatientDetails patientDetails) {
        patientDetailsRepository.save(patientDetails);
    }

    
    public void updateProfile(PatientDetails updatedDetails) {
        // Update PatientDetails
        PatientDetails existing = patientDetailsRepository.findById(updatedDetails.getId())
                                   .orElseThrow(() -> new RuntimeException("Patient details not found"));
        existing.setAddress(updatedDetails.getAddress());
        existing.setCity(updatedDetails.getCity());
        existing.setBloodGroup(updatedDetails.getBloodGroup());
        existing.setDateOfBirth(updatedDetails.getDateOfBirth());
        existing.setGender(updatedDetails.getGender());

        
        existing.getUser().setName(updatedDetails.getUser().getName());

        
        userRepository.save(existing.getUser());
        patientDetailsRepository.save(existing);
    }
    
    
    
    public PatientDetails findByUserEmail(String email) {
        User user = userRepository.findByEmail(email)
                     .orElseThrow(() -> new RuntimeException("User not found"));
        return patientDetailsRepository.findByUser(user)
                     .orElseThrow(() -> new RuntimeException("Patient details not found"));
    }


    
    public void changePassword(String email, String oldPassword, String newPassword) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 🔥 CORRECT WAY
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Old password is incorrect");
        }

        // Encrypt new password before saving
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    
    
 

    public void savePatientInfoForUser(PatientDetails patientDetails, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        patientDetails.setUser(user);
        patientDetailsRepository.save(patientDetails);
    }
}
