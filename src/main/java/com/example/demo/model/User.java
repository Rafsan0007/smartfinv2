package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    // --- FIX: Explicitly set length to 255 to prevent truncation ---
    @Column(nullable = false, length = 255)
    private String password;

    private double monthlyGoal;

    // --- GETTERS & SETTERS ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public double getMonthlyGoal() { return monthlyGoal; }
    public void setMonthlyGoal(double monthlyGoal) { this.monthlyGoal = monthlyGoal; }
}