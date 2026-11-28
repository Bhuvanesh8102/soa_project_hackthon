package com.healthconnect.prescriptionservice;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/prescriptions")
public class PrescriptionController {

    @Autowired
    private PrescriptionRepository repository;

    @PostConstruct
    public void initData() {
        if (repository.count() == 0) {
            repository.save(new Prescription(101L, 1L, 1L, "Atorvastatin 10mg", "Once daily at bedtime", LocalDate.now().toString()));
            repository.save(new Prescription(102L, 2L, 2L, "Amoxicillin 500mg", "Twice daily after meals for 5 days", LocalDate.now().toString()));
            repository.save(new Prescription(103L, 3L, 7L, "Paracetamol 650mg", "Take 1 tablet every 8 hours if fever", LocalDate.now().toString()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Prescription>> getAll() {
        return ResponseEntity.ok(repository.findAll());
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Prescription>> getByPatientId(@PathVariable Long patientId) {
        return ResponseEntity.ok(repository.findByPatientId(patientId));
    }

    @PostMapping
    public ResponseEntity<Prescription> create(@RequestBody Prescription prescription) {
        if (prescription.getIssuedDate() == null || prescription.getIssuedDate().isBlank()) {
            prescription.setIssuedDate(LocalDate.now().toString());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(prescription));
    }

    @PostMapping("/quick-add")
    public ResponseEntity<Prescription> quickAdd(
            @RequestParam(defaultValue = "101") Long appointmentId,
            @RequestParam Long patientId,
            @RequestParam(defaultValue = "1") Long practitionerId,
            @RequestParam String medications,
            @RequestParam(defaultValue = "Twice daily after food") String dosageInstructions) {
        Prescription rx = new Prescription(appointmentId, patientId, practitionerId, medications, dosageInstructions, LocalDate.now().toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(rx));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Prescription not found: " + id));
        }
        repository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Prescription deleted", "deletedId", id));
    }
}