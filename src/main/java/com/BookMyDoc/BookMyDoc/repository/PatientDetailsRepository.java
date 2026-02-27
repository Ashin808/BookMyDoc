package com.BookMyDoc.BookMyDoc.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.BookMyDoc.BookMyDoc.entity.PatientDetails;
import com.BookMyDoc.BookMyDoc.entity.User;

@Repository
public interface PatientDetailsRepository extends JpaRepository<PatientDetails, Long> {
	Optional<PatientDetails> findByUser(User user);
	
	Optional<PatientDetails> findByUserId(Long userId);
	
}
