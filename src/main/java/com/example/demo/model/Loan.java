package com.example.demo.model;

import jakarta.persistence.*;
import lombok.Data; // If using Lombok, otherwise use manual Getters/Setters below
import java.time.LocalDate;

@Entity
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String personName;
    private String phoneNumber; // Validated for BD (+880...)
    private double amount;
    private LocalDate dueDate;

    // TYPE: "PAYABLE" (I owe them) or "RECEIVABLE" (They owe me)
    private String type;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // --- MANUAL GETTERS & SETTERS ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPersonName() { return personName; }
    public void setPersonName(String personName) { this.personName = personName; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}