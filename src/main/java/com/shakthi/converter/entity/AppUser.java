package com.shakthi.converter.entity;

import jakarta.persistence.*;

@Entity
public class AppUser {
    public Long getId() {
        return id;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public AppUser(String name, String apiKey) {
        this.name = name;
        this.apiKey = apiKey;
    }

    private String name;

    public String getApiKey() {
        return apiKey;
    }

    public String getName() {
        return name;
    }

    @Column(unique = true, nullable = false)
    private String apiKey;

    protected AppUser() {}


}
