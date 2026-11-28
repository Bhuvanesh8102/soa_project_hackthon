package com.healthconnect.practitionerservice;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.PostConstruct;

@RestController
@RequestMapping("/api/v1/practitioners")
public class PractitionerController {

    @Autowired
    private PractitionerRepository repository;

    // Pre-seed 10 multi-specialty doctors on startup
    @PostConstruct
    public void initData() {
        if (repository.count() == 0) {
            repository.save(new Practitioner("Dr. Sarah Jenkins", "Cardiology"));
            repository.save(new Practitioner("Dr. Alan Grant", "Pediatrics"));
            repository.save(new Practitioner("Dr. Robert Chen", "Neurology"));
            repository.save(new Practitioner("Dr. Priya Sharma", "Dermatology"));
            repository.save(new Practitioner("Dr. Michael Chang", "Orthopedics"));
            repository.save(new Practitioner("Dr. Ananya Reddy", "Gynecology"));
            repository.save(new Practitioner("Dr. Vikram Malhotra", "General Medicine"));
            repository.save(new Practitioner("Dr. Elena Rostova", "Psychiatry"));
            repository.save(new Practitioner("Dr. Rajesh Iyer", "Cardiology"));
            repository.save(new Practitioner("Dr. Samantha Reed", "Endocrinology"));
        }
    }

    // 1. Get all practitioners
    @GetMapping
    public ResponseEntity<List<Practitioner>> getAll() {
        return ResponseEntity.ok(repository.findAll());
    }

    // 2. Filter only available doctors
    @GetMapping("/available")
    public ResponseEntity<List<Practitioner>> getAvailablePractitioners(
            @RequestParam(required = false) String specialty) {
        List<Practitioner> list = repository.findAll().stream()
                .filter(Practitioner::isAvailable)
                .filter(p -> specialty == null || p.getSpecialty().equalsIgnoreCase(specialty))
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    // 3. Quick availability status check by ID
    @GetMapping("/{id}/availability")
    public ResponseEntity<?> checkAvailability(@PathVariable Long id) {
        Optional<Practitioner> doc = repository.findById(id);
        if (doc.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Practitioner not found with ID: " + id));
        }
        return ResponseEntity.ok(Map.of(
            "practitionerId", doc.get().getId(),
            "name", doc.get().getName(),
            "specialty", doc.get().getSpecialty(),
            "available", doc.get().isAvailable()
        ));
    }

    // 4. Quick add doctor via Query Parameters or JSON Body
    @PostMapping("/quick-add")
    public ResponseEntity<Practitioner> quickAdd(
            @RequestParam String name,
            @RequestParam String specialty) {
        Practitioner doc = new Practitioner(name, specialty);
        doc.setAvailable(true);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(doc));
    }

    @PostMapping
    public ResponseEntity<Practitioner> create(@RequestBody Practitioner practitioner) {
        practitioner.setAvailable(true);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(practitioner));
    }

    // 5. Reserve slot (sets available = false) -> used by OpenFeign
    @PutMapping("/{id}/reserve")
    public ResponseEntity<?> reserveSlot(@PathVariable Long id) {
        Optional<Practitioner> optionalDoc = repository.findById(id);
        if (optionalDoc.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Practitioner not found with ID: " + id));
        }

        Practitioner doc = optionalDoc.get();
        if (!doc.isAvailable()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Practitioner with ID " + id + " is already booked."));
        }

        doc.setAvailable(false);
        return ResponseEntity.ok(repository.save(doc));
    }

    // 6. Release slot (sets available = true)
    @PutMapping("/{id}/release")
    public ResponseEntity<?> releaseSlot(@PathVariable Long id) {
        Optional<Practitioner> optionalDoc = repository.findById(id);
        if (optionalDoc.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Practitioner not found with ID: " + id));
        }

        Practitioner doc = optionalDoc.get();
        doc.setAvailable(true);
        return ResponseEntity.ok(repository.save(doc));
    }
 // 7. Delete practitioner (Completes full CRUD: GET, POST, PUT, DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePractitioner(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Practitioner not found with ID: " + id));
        }
        repository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Practitioner deleted successfully", "deletedId", id));
    }
}