package com.placemant_team.agent_system.compny_db;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Company_Entity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String companyName;

    private String email;

    private LocalDateTime completedAt;

    public Company_Entity() {}

    public Company_Entity(String companyName, String email) {
        this.companyName = companyName;
        this.email = email;
    }

    public Long getId() { return id; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}