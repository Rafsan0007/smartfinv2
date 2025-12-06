package com.example.demo.model;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
@Entity
@DiscriminatorValue("INCOME")
public class Income extends Transaction {
    @Override
    public double applyImpact(double currentBalance) { return currentBalance + getAmount(); }
}

