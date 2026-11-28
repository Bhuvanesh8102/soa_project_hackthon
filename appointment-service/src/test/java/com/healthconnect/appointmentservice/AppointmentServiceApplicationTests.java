package com.healthconnect.appointmentservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = "eureka.client.enabled=false")
class AppointmentServiceApplicationTests {

    @Autowired
    private AppointmentController controller;

    @MockitoBean
    private PractitionerClient practitionerClient;

    @Test
    void contextLoads() {
        assertNotNull(controller);
    }

    @Test
    void testBookAppointmentAndPersist() {
        when(practitionerClient.reserveDoctor(1L))
            .thenReturn(Map.of("id", 1L, "name", "Dr. Sarah Jenkins", "available", false));

        ResponseEntity<?> response = controller.bookAppointment(1L, "Sai Mukesh");
        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void testGetAllAppointments() {
        ResponseEntity<?> response = controller.getAllAppointments();
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
    }
}