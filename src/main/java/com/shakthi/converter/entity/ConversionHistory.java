package com.shakthi.converter.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class ConversionHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    protected ConversionHistory(){

    }



    public Long getId() {
        return id;
    }

    public String getFromCurrency() {
        return fromCurrency;
    }

    public String getToCurrency() {
        return toCurrency;
    }

    public double getAmount() {
        return amount;
    }

    public double getRate() {
        return rate;
    }

    public double getResult() {
        return result;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


    public ConversionHistory(String fromCurrency, String toCurrency, double amount, double rate, double result, Long userId) {
        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;
        this.amount = amount;
        this.rate = rate;
        this.result = result;
        this.userId = userId;
        this.createdAt = LocalDateTime.now();

    }

    private String fromCurrency;
    private String toCurrency;
    private double amount;
    private double rate;
    private double result;


    public Long getUserId() {
        return userId;
    }

    private Long userId;


    private LocalDateTime createdAt;
}
