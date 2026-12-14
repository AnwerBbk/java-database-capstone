
package com.example.demo.service;

import com.example.demo.models.Appointment;
import com.example.demo.models.User;
import com.example.demo.models.Patient;
import com.example.demo.models.Doctor;

import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.DoctorRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            UserRepository userRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository) {

        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    // Get the authenticated user using JWT username
    private User getCurrentUser(Authentication authentication) {

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not found"
                ));
    }

    private Patient getCurrentPatient(User user) {

        return patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Patient profile not found"
                ));
    }

    private Doctor getCurrentDoctor(User user) {

        return doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Doctor profile not found"
                ));
    }

    // ADMIN sees all appointments
    // DOCTOR sees only his appointments
    // PATIENT sees only his appointments
    public List<Appointment> getAllAppointments(
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        switch (user.getRole()) {

            case ADMIN:
                return appointmentRepository.findAll();

            case DOCTOR:
                Doctor doctor = getCurrentDoctor(user);
                return appointmentRepository.findByDoctorId(doctor.getId());

            case PATIENT:
                Patient patient = getCurrentPatient(user);
                return appointmentRepository.findByPatientId(patient.getId());

            default:
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Access denied"
                );
        }
    }

    // A user can access only his own appointment
    public Optional<Appointment> getAppointmentById(
            Long id,
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        Optional<Appointment> result =
                appointmentRepository.findById(id);

        if (result.isEmpty()) {
            return Optional.empty();
        }

        Appointment appointment = result.get();

        if (user.getRole() == User.Role.ADMIN) {
            return result;
        }

        if (user.getRole() == User.Role.PATIENT) {

            Patient patient = getCurrentPatient(user);

            if (appointment.getPatientId().equals(patient.getId())) {
                return result;
            }
        }

        if (user.getRole() == User.Role.DOCTOR) {

            Doctor doctor = getCurrentDoctor(user);

            if (appointment.getDoctorId().equals(doctor.getId())) {
                return result;
            }
        }

        return Optional.empty();
    }

    // PATIENT creates an appointment for himself
    // ADMIN can create an appointment for any valid patient
    public Appointment createAppointment(
            Appointment appointment,
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        if (user.getRole() == User.Role.PATIENT) {

            Patient patient = getCurrentPatient(user);

            // Never trust patientId sent by the client
            appointment.setPatientId(patient.getId());

        } else if (user.getRole() == User.Role.ADMIN) {

            if (appointment.getPatientId() == null
                    || !patientRepository.existsById(
                    appointment.getPatientId())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid patient ID"
                );
            }

        } else {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot create appointments"
            );
        }

        if (appointment.getDoctorId() == null
                || !doctorRepository.existsById(
                appointment.getDoctorId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid doctor ID"
            );
        }

        return appointmentRepository.save(appointment);
    }

    // ADMIN can update all fields
    // DOCTOR can update only his own appointment
    public Optional<Appointment> updateAppointment(
            Long id,
            Appointment updatedAppointment,
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        Optional<Appointment> result =
                appointmentRepository.findById(id);

        if (result.isEmpty()) {
            return Optional.empty();
        }

        Appointment appointment = result.get();

        if (user.getRole() == User.Role.ADMIN) {

            if (updatedAppointment.getPatientId() == null
                    || !patientRepository.existsById(
                    updatedAppointment.getPatientId())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid patient ID"
                );
            }

            if (updatedAppointment.getDoctorId() == null
                    || !doctorRepository.existsById(
                    updatedAppointment.getDoctorId())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid doctor ID"
                );
            }

            appointment.setPatientId(
                    updatedAppointment.getPatientId()
            );

            appointment.setDoctorId(
                    updatedAppointment.getDoctorId()
            );

        } else if (user.getRole() == User.Role.DOCTOR) {

            Doctor doctor = getCurrentDoctor(user);

            if (!appointment.getDoctorId().equals(doctor.getId())) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You cannot update another doctor's appointment"
                );
            }

            // Doctor cannot change patientId or doctorId

        } else {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update appointments"
            );
        }

        appointment.setAppointmentDate(
                updatedAppointment.getAppointmentDate()
        );

        appointment.setAppointmentTime(
                updatedAppointment.getAppointmentTime()
        );

        appointment.setStatus(updatedAppointment.getStatus());

        appointment.setReason(updatedAppointment.getReason());

        return Optional.of(
                appointmentRepository.save(appointment)
        );
    }

    // ADMIN only
    public boolean deleteAppointment(
            Long id,
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        if (user.getRole() != User.Role.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only ADMIN can delete appointments"
            );
        }

        if (!appointmentRepository.existsById(id)) {
            return false;
        }

        appointmentRepository.deleteById(id);

        return true;
    }
}
