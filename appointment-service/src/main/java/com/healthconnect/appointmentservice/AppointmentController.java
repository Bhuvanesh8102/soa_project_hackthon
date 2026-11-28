package com.healthconnect.appointmentservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    @Autowired
    private PractitionerClient practitionerClient;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @PostMapping("/book")
    public ResponseEntity<?> bookAppointment(
            @RequestParam Long practitionerId,
            @RequestParam String patientName) {
        try {
            Map<String, Object> reservedDoctor = practitionerClient.reserveDoctor(practitionerId);
            String roomUrl = "https://meet.healthconnect.com/room/" + UUID.randomUUID();
            String appointmentCode = "APT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            Appointment appt = new Appointment();
            appt.setAppointmentCode(appointmentCode);
            appt.setPractitionerId(practitionerId);
            appt.setPractitionerName(String.valueOf(reservedDoctor.get("name")));
            appt.setPatientName(patientName);
            appt.setStatus("CONFIRMED");
            appt.setConsultationRoomUrl(roomUrl);
            appt.setBookingTime(LocalDateTime.now().toString());
            appointmentRepository.save(appt);

            Map<String, Object> response = new HashMap<>();
            response.put("appointmentId", appointmentCode);
            response.put("patientName", patientName);
            response.put("status", "CONFIRMED");
            response.put("consultationRoomUrl", roomUrl);
            response.put("bookingTime", appt.getBookingTime());
            response.put("practitionerDetails", reservedDoctor);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to book appointment");
            error.put("reason", e.getMessage() != null ? e.getMessage() : "Doctor is already booked or unavailable.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }
    }

    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        return ResponseEntity.ok(appointmentRepository.findAll());
    }
}