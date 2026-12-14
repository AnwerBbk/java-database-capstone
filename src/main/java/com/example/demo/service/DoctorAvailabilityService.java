
package com.example.demo.service;

import com.example.demo.models.DoctorAvailability;
import com.example.demo.repository.DoctorAvailabilityRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DoctorAvailabilityService {

    private final DoctorAvailabilityRepository repository;

    public DoctorAvailabilityService(
            DoctorAvailabilityRepository repository) {
        this.repository = repository;
    }

    public List<DoctorAvailability> getAllAvailabilities() {
        return repository.findAll();
    }

    public DoctorAvailability getAvailabilityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Availability not found: " + id));
    }

    public List<DoctorAvailability> getByDoctorId(Long doctorId) {
        return repository.findByDoctorId(doctorId);
    }

    public List<DoctorAvailability> getByDate(LocalDate date) {
        return repository.findByAvailableDate(date);
    }

    public DoctorAvailability createAvailability(
            DoctorAvailability availability) {

        validateTime(availability);

        return repository.save(availability);
    }

    public DoctorAvailability updateAvailability(
            Long id, DoctorAvailability updatedAvailability) {

        DoctorAvailability availability = getAvailabilityById(id);

        updatedAvailability.setId(id);
        validateTime(updatedAvailability);

        availability.setDoctorId(updatedAvailability.getDoctorId());
        availability.setAvailableDate(
                updatedAvailability.getAvailableDate());
        availability.setStartTime(updatedAvailability.getStartTime());
        availability.setEndTime(updatedAvailability.getEndTime());

        return repository.save(availability);
    }

    public void deleteAvailability(Long id) {
        DoctorAvailability availability = getAvailabilityById(id);
        repository.delete(availability);
    }

    private void validateTime(DoctorAvailability availability) {
        if (availability.getStartTime() == null
                || availability.getEndTime() == null
                || !availability.getEndTime()
                .isAfter(availability.getStartTime())) {
            throw new IllegalArgumentException(
                    "End time must be after start time");
        }
    }
}
