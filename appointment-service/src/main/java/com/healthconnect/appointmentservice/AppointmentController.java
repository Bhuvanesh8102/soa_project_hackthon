package com.healthconnect.appointmentservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    @Autowired
    private PractitionerClient practitionerClient;

    private static final List prescriptions = Collections.synchronizedList(new ArrayList());

    @PostMapping("/book")
    public ResponseEntity<?> bookAppointment(
            @RequestParam Long practitionerId, 
            @RequestParam String patientName) {
        try {
            Map reservedDoctor = practitionerClient.reserveDoctor(practitionerId);
            String roomUrl = "https://meet.healthconnect.com/room/" + UUID.randomUUID();

            Map<String, Object> response = new HashMap<>();
            response.put("appointmentId", UUID.randomUUID().toString());
            response.put("patientName", patientName);
            response.put("status", "CONFIRMED");
            response.put("consultationRoomUrl", roomUrl);
            response.put("practitionerDetails", reservedDoctor);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to book appointment");
            error.put("reason", e.getMessage() != null ? e.getMessage() : "Doctor is already booked or unavailable.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }
    }

    @PostMapping("/prescriptions")
    public ResponseEntity<?> generatePrescription(
            @RequestParam String appointmentId,
            @RequestParam String medication,
            @RequestParam String dosage,
            @RequestParam String instructions) {

        Map<String, Object> prescription = new HashMap<>();
        prescription.put("prescriptionId", "RX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        prescription.put("appointmentId", appointmentId);
        prescription.put("medication", medication);
        prescription.put("dosage", dosage);
        prescription.put("instructions", instructions);
        prescription.put("issuedAt", LocalDateTime.now().toString());
        prescription.put("status", "DISPATCHED_TO_PHARMACY");

        prescriptions.add(prescription);
        return ResponseEntity.status(HttpStatus.CREATED).body(prescription);
    }

    @GetMapping("/prescriptions")
    public ResponseEntity<?> getAllPrescriptions() {
        return ResponseEntity.ok(prescriptions);
    }
}