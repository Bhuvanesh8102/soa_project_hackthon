package com.healthconnect.appointmentservice;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.Map;

@FeignClient(name = "PRACTITIONER-SERVICE")
public interface PractitionerClient {

    @PutMapping("/api/v1/practitioners/{id}/reserve")
    Map<String, Object> reserveDoctor(@PathVariable("id") Long id);

    @PutMapping("/api/v1/practitioners/{id}/release")
    Map<String, Object> releaseDoctor(@PathVariable("id") Long id);
}