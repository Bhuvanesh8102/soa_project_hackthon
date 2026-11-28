package com.healthconnect.practitionerservice;

import jakarta.persistence.*;

@Entity
@Table(name = "practitioner")
public class Practitioner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String specialty;
    private boolean available = true;

    public Practitioner() {}

    public Practitioner(String name, String specialty) {
        this.name = name;
        this.specialty = specialty;
        this.available = true;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}