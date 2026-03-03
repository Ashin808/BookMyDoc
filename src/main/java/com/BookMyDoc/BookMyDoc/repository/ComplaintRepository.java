package com.BookMyDoc.BookMyDoc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.BookMyDoc.BookMyDoc.entity.Complaints;
import com.BookMyDoc.BookMyDoc.entity.User;
import com.BookMyDoc.BookMyDoc.enums.ComplaintStatus;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaints, Long> {

    // All complaints raised by a specific user
    List<Complaints> findByRaisedByOrderByCreatedAtDesc(User user);

    // All complaints with a specific status (for admin)
    List<Complaints> findByStatusOrderByCreatedAtDesc(ComplaintStatus status);

    // All complaints ordered by date (for admin)
    List<Complaints> findAllByOrderByCreatedAtDesc();
}
