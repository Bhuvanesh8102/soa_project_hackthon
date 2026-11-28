package com.healthconnect.apigateway;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String username, @RequestParam String password) {
        // Simple credential validation for testing and evaluation demo
        if ("doctor".equals(username) && "password123".equals(password)) {
            String token = jwtUtil.generateToken(username, "ROLE_DOCTOR");
            return ResponseEntity.ok(Map.of("token", token, "type", "Bearer"));
        } else if ("patient".equals(username) && "password123".equals(password)) {
            String token = jwtUtil.generateToken(username, "ROLE_PATIENT");
            return ResponseEntity.ok(Map.of("token", token, "type", "Bearer"));
        }
        return ResponseEntity.status(401).body(Map.of("error", "Invalid Credentials"));
    }
}