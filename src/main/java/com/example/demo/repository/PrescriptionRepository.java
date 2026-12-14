package com.example.demo.repository;

import com.example.demo.models.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findByAppointmentIdIn(List<Long> appointmentIds);
}