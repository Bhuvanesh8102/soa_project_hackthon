package com.healthconnect.patientservice;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/patients")
public class PatientController {

    @Autowired
    private PatientRepository repository;

    @PostConstruct
    public void initData() {
        if (repository.count() == 0) {
            repository.save(new Patient("John Doe", 34, "Male", "Hypertension"));
            repository.save(new Patient("Alice Smith", 28, "Female", "Asthma"));
            repository.save(new Patient("Sai Mukesh", 21, "Male", "General Checkup"));
            repository.save(new Patient("Rahul Verma", 45, "Male", "Type 2 Diabetes"));
            repository.save(new Patient("Sneha Patel", 30, "Female", "Migraine"));
        }
    }

    @GetMapping
    public ResponseEntity<List<Patient>> getAll() {
        return ResponseEntity.ok(repository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Optional<Patient> patient = repository.findById(id);
        if (patient.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Patient not found with ID: " + id));
        }
        return ResponseEntity.ok(patient.get());
    }

    // Fast quick-add patient endpoint via URL params (no complex JSON needed)
    @PostMapping("/quick-add")
    public ResponseEntity<Patient> quickAdd(
            @RequestParam String name,
            @RequestParam(defaultValue = "25") int age,
            @RequestParam(defaultValue = "Other") String gender,
            @RequestParam(defaultValue = "None") String medicalHistory) {
        Patient patient = new Patient(name, age, gender, medicalHistory);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(patient));
    }

    @PostMapping
    public ResponseEntity<Patient> register(@RequestBody Patient patient) {
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(patient));
    }
}