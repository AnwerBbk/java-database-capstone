
package com.example.demo.controller;

import com.example.demo.models.DoctorAvailability;
import com.example.demo.service.DoctorAvailabilityService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctor-availability")
public class DoctorAvailabilityController {

    private final DoctorAvailabilityService service;

    public DoctorAvailabilityController(
            DoctorAvailabilityService service) {
        this.service = service;
    }

    @GetMapping
    public List<DoctorAvailability> getAllAvailabilities() {
        return service.getAllAvailabilities();
    }

    @GetMapping("/{id}")
    public DoctorAvailability getAvailabilityById(
            @PathVariable Long id) {
        return service.getAvailabilityById(id);
    }

    @GetMapping("/doctor/{doctorId}")
    public List<DoctorAvailability> getByDoctorId(
            @PathVariable Long doctorId) {
        return service.getByDoctorId(doctorId);
    }

    @GetMapping("/date/{date}")
    public List<DoctorAvailability> getByDate(
            @PathVariable LocalDate date) {
        return service.getByDate(date);
    }

    @PostMapping
    public DoctorAvailability createAvailability(
            @RequestBody DoctorAvailability availability) {
        return service.createAvailability(availability);
    }

    @PutMapping("/{id}")
    public DoctorAvailability updateAvailability(
            @PathVariable Long id,
            @RequestBody DoctorAvailability availability) {
        return service.updateAvailability(id, availability);
    }

    @DeleteMapping("/{id}")
    public void deleteAvailability(@PathVariable Long id) {
        service.deleteAvailability(id);
    }
}
