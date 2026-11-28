package com.healthconnect.practitionerservice;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PractitionerServiceApplicationTests {

    @Autowired
    private PractitionerController controller;

    @Test
    @DisplayName("Unit/Integration: Positive Test - Fetch All Practitioners")
    void testGetAllPractitioners() {
        ResponseEntity<List<Practitioner>> response = controller.getAll();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().size() >= 2);
    }

    @Test
    @DisplayName("Unit/Integration: Negative Test - Practitioner Not Found")
    void testPractitionerNotFound() {
        ResponseEntity<?> response = controller.getById(999L);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("Unit/Integration: Positive Test - Slot Reservation State")
    void testReserveAndReleaseSlot() {
        // Reserve doctor 1
        ResponseEntity<?> reserveResponse = controller.reserveSlot(1L);
        assertEquals(HttpStatus.OK, reserveResponse.getStatusCode());

        // Negative check: Attempting to reserve an already-booked doctor returns 409
        ResponseEntity<?> conflictResponse = controller.reserveSlot(1L);
        assertEquals(HttpStatus.CONFLICT, conflictResponse.getStatusCode());

        // Release doctor 1 back to available
        ResponseEntity<?> releaseResponse = controller.releaseSlot(1L);
        assertEquals(HttpStatus.OK, releaseResponse.getStatusCode());
    }
}