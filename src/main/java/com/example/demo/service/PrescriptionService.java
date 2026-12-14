
package com.example.demo.service;

import com.example.demo.models.Appointment;
import com.example.demo.models.Doctor;
import com.example.demo.models.Patient;
import com.example.demo.models.Prescription;
import com.example.demo.models.User;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.PrescriptionRepository;
import com.example.demo.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public PrescriptionService(
            PrescriptionRepository prescriptionRepository,
            AppointmentRepository appointmentRepository,
            UserRepository userRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository) {

        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private List<Long> getAccessibleAppointmentIds(User user) {
        String role = user.getRole().name();

        if ("DOCTOR".equals(role)) {
            Doctor doctor = doctorRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.FORBIDDEN, "Doctor profile not found"));

            return appointmentRepository.findByDoctorId(doctor.getId())
                    .stream()
                    .map(Appointment::getId)
                    .toList();
        }

        if ("PATIENT".equals(role)) {
            Patient patient = patientRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.FORBIDDEN, "Patient profile not found"));

            return appointmentRepository.findByPatientId(patient.getId())
                    .stream()
                    .map(Appointment::getId)
                    .toList();
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Access denied");
    }

    public List<Prescription> getAllPrescriptions(
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        if ("ADMIN".equals(user.getRole().name())) {
            return prescriptionRepository.findAll();
        }

        List<Long> appointmentIds = getAccessibleAppointmentIds(user);

        if (appointmentIds.isEmpty()) {
            return List.of();
        }

        return prescriptionRepository.findByAppointmentIdIn(appointmentIds);
    }

    public Optional<Prescription> getPrescriptionById(
            Long id, Authentication authentication) {

        User user = getCurrentUser(authentication);

        Optional<Prescription> prescription =
                prescriptionRepository.findById(id);

        if (prescription.isEmpty()) {
            return Optional.empty();
        }

        if ("ADMIN".equals(user.getRole().name())) {
            return prescription;
        }

        List<Long> appointmentIds = getAccessibleAppointmentIds(user);

        if (appointmentIds.contains(
                prescription.get().getAppointmentId())) {
            return prescription;
        }

        return Optional.empty();
    }

    public Prescription createPrescription(
            Prescription prescription, Authentication authentication) {

        User user = getCurrentUser(authentication);

        if (prescription.getAppointmentId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Appointment ID is required");
        }

        Appointment appointment = appointmentRepository
                .findById(prescription.getAppointmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Appointment not found"));

        String role = user.getRole().name();

        if ("ADMIN".equals(role)) {
            return prescriptionRepository.save(prescription);
        }

        if ("DOCTOR".equals(role)) {
            Doctor doctor = doctorRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.FORBIDDEN, "Doctor profile not found"));

            if (!doctor.getId().equals(appointment.getDoctorId())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You can only prescribe for your own appointments");
            }

            return prescriptionRepository.save(prescription);
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Access denied");
    }

    public boolean deletePrescription(
            Long id, Authentication authentication) {

        User user = getCurrentUser(authentication);

        if (!"ADMIN".equals(user.getRole().name())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only ADMIN can delete prescriptions");
        }

        if (!prescriptionRepository.existsById(id)) {
            return false;
        }

        prescriptionRepository.deleteById(id);
        return true;
    }
}
