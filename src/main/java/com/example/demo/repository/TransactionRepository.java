package com.example.demo.repository;

import com.example.demo.model.Transaction;
import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Default load (All time)
    List<Transaction> findAllByUserOrderByDateDesc(User user);

    // NEW: Filter by Date Range (For "This Month" / "This Year")
    List<Transaction> findAllByUserAndDateBetweenOrderByDateDesc(User user, LocalDate start, LocalDate end);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.category = :category AND TYPE(t) = Expense AND t.user = :user")
    Double sumExpensesByCategory(String category, User user);

    Transaction findByIdAndUser(Long id, User user);
}
