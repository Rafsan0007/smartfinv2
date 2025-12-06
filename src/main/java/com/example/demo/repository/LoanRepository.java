package com.example.demo.repository;

import com.example.demo.model.Loan;
import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findAllByUser(User user);

    // Check if this number exists for this user (to prevent duplicates for different people)
    boolean existsByPhoneNumberAndUser(String phoneNumber, User user);

    // Helper to find who owns this number
    Loan findFirstByPhoneNumberAndUser(String phoneNumber, User user);

    // Helper to find existing loan for editing
    Loan findByIdAndUser(Long id, User user);
}