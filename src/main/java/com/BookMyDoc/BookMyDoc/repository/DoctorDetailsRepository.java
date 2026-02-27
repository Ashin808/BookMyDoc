package com.BookMyDoc.BookMyDoc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.BookMyDoc.BookMyDoc.entity.DoctorDetails;
import com.BookMyDoc.BookMyDoc.enums.AccountStatus;
import com.BookMyDoc.BookMyDoc.enums.UserRole;

public interface DoctorDetailsRepository extends JpaRepository<DoctorDetails, Long> {

	List<DoctorDetails> findByUser_StatusAndUser_Role(AccountStatus status, UserRole role);

	List<DoctorDetails> findByUser_RoleAndUser_Status(UserRole role, AccountStatus status);

	DoctorDetails findByUser_Email(String email);

	
	
	List<DoctorDetails> findByUser_Status(AccountStatus status);

}
