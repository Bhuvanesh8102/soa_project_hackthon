package com.healthconnect.appointmentservice;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AppointmentServiceApplicationTests {

    @Autowired
    private AppointmentController controller;

    @Test
    @DisplayName("Unit/Integration: Positive Test - Generate Digital Prescription")
    void testGeneratePrescription() {
        ResponseEntity<?> response = controller.generatePrescription(
                "APPT-101", 
                "Amoxicillin", 
                "500mg", 
                "Twice daily after food"
        );

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    @DisplayName("Unit/Integration: Positive Test - Fetch Prescriptions Store")
    void testGetAllPrescriptions() {
        ResponseEntity<?> response = controller.getAllPrescriptions();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }
}