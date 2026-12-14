
package com.example.demo.controller;

import com.example.demo.models.Prescription;
import com.example.demo.service.PrescriptionService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @GetMapping
    public List<Prescription> getAllPrescriptions(
            Authentication authentication) {
        return prescriptionService.getAllPrescriptions(authentication);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Prescription> getPrescriptionById(
            @PathVariable Long id,
            Authentication authentication) {

        return prescriptionService.getPrescriptionById(id, authentication)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Prescription createPrescription(
            @RequestBody Prescription prescription,
            Authentication authentication) {

        return prescriptionService.createPrescription(
                prescription, authentication);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePrescription(
            @PathVariable Long id,
            Authentication authentication) {

        boolean deleted = prescriptionService.deletePrescription(
                id, authentication);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
