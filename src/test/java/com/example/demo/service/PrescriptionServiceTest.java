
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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PrescriptionServiceTest {

    private PrescriptionRepository prescriptionRepository;
    private AppointmentRepository appointmentRepository;
    private UserRepository userRepository;
    private PatientRepository patientRepository;
    private DoctorRepository doctorRepository;

    private PrescriptionService prescriptionService;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        prescriptionRepository = mock(PrescriptionRepository.class);
        appointmentRepository = mock(AppointmentRepository.class);
        userRepository = mock(UserRepository.class);
        patientRepository = mock(PatientRepository.class);
        doctorRepository = mock(DoctorRepository.class);

        prescriptionService = new PrescriptionService(
                prescriptionRepository,
                appointmentRepository,
                userRepository,
                patientRepository,
                doctorRepository
        );

        authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
    }

    private User createUser(Long id, String username, User.Role role) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setRole(role);
        return user;
    }

    @Test
    void adminShouldSeeAllPrescriptions() {
        User admin = createUser(1L, "admin", User.Role.ADMIN);

        Prescription prescription1 = new Prescription();
        prescription1.setId(1L);

        Prescription prescription2 = new Prescription();
        prescription2.setId(2L);

        when(authentication.getName()).thenReturn("admin");
        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(admin));

        when(prescriptionRepository.findAll())
                .thenReturn(List.of(prescription1, prescription2));

        List<Prescription> result =
                prescriptionService.getAllPrescriptions(authentication);

        assertEquals(2, result.size());
        verify(prescriptionRepository).findAll();
    }

    @Test
    void doctorShouldSeeOnlyPrescriptionsForTheirAppointments() {
        User doctorUser = createUser(2L, "doctor1", User.Role.DOCTOR);

        Doctor doctor = new Doctor();
        doctor.setId(10L);

        Appointment appointment = new Appointment();
        appointment.setId(100L);

        Prescription ownPrescription = new Prescription();
        ownPrescription.setId(1L);
        ownPrescription.setAppointmentId(100L);

        when(authentication.getName()).thenReturn("doctor1");
        when(userRepository.findByUsername("doctor1"))
                .thenReturn(Optional.of(doctorUser));

        when(doctorRepository.findByUserId(2L))
                .thenReturn(Optional.of(doctor));

        when(appointmentRepository.findByDoctorId(10L))
                .thenReturn(List.of(appointment));

        when(prescriptionRepository.findByAppointmentIdIn(List.of(100L)))
                .thenReturn(List.of(ownPrescription));

        List<Prescription> result =
                prescriptionService.getAllPrescriptions(authentication);

        assertEquals(1, result.size());
        assertEquals(100L, result.get(0).getAppointmentId());

        verify(prescriptionRepository)
                .findByAppointmentIdIn(List.of(100L));
        verify(prescriptionRepository, never()).findAll();
    }

    @Test
    void patientShouldSeeOnlyPrescriptionsForTheirAppointments() {
        User patientUser = createUser(4L, "patient1", User.Role.PATIENT);

        Patient patient = new Patient();
        patient.setId(20L);

        Appointment appointment = new Appointment();
        appointment.setId(200L);

        Prescription ownPrescription = new Prescription();
        ownPrescription.setId(2L);
        ownPrescription.setAppointmentId(200L);

        when(authentication.getName()).thenReturn("patient1");
        when(userRepository.findByUsername("patient1"))
                .thenReturn(Optional.of(patientUser));

        when(patientRepository.findByUserId(4L))
                .thenReturn(Optional.of(patient));

        when(appointmentRepository.findByPatientId(20L))
                .thenReturn(List.of(appointment));

        when(prescriptionRepository.findByAppointmentIdIn(List.of(200L)))
                .thenReturn(List.of(ownPrescription));

        List<Prescription> result =
                prescriptionService.getAllPrescriptions(authentication);

        assertEquals(1, result.size());
        assertEquals(200L, result.get(0).getAppointmentId());

        verify(prescriptionRepository)
                .findByAppointmentIdIn(List.of(200L));
        verify(prescriptionRepository, never()).findAll();
    }

    @Test
    void doctorShouldNotAccessAnotherDoctorsPrescription() {
        User doctorUser = createUser(2L, "doctor1", User.Role.DOCTOR);

        Doctor doctor = new Doctor();
        doctor.setId(10L);

        Appointment ownAppointment = new Appointment();
        ownAppointment.setId(100L);

        Prescription otherPrescription = new Prescription();
        otherPrescription.setId(2L);
        otherPrescription.setAppointmentId(200L);

        when(authentication.getName()).thenReturn("doctor1");
        when(userRepository.findByUsername("doctor1"))
                .thenReturn(Optional.of(doctorUser));

        when(doctorRepository.findByUserId(2L))
                .thenReturn(Optional.of(doctor));

        when(appointmentRepository.findByDoctorId(10L))
                .thenReturn(List.of(ownAppointment));

        when(prescriptionRepository.findById(2L))
                .thenReturn(Optional.of(otherPrescription));

        Optional<Prescription> result =
                prescriptionService.getPrescriptionById(2L, authentication);

        assertTrue(result.isEmpty());
    }

    @Test
    void doctorShouldCreatePrescriptionForOwnAppointment() {
        User doctorUser = createUser(2L, "doctor1", User.Role.DOCTOR);

        Doctor doctor = new Doctor();
        doctor.setId(10L);

        Appointment appointment = new Appointment();
        appointment.setId(100L);
        appointment.setDoctorId(10L);

        Prescription prescription = new Prescription();
        prescription.setAppointmentId(100L);

        when(authentication.getName()).thenReturn("doctor1");
        when(userRepository.findByUsername("doctor1"))
                .thenReturn(Optional.of(doctorUser));
        when(appointmentRepository.findById(100L))
                .thenReturn(Optional.of(appointment));
        when(doctorRepository.findByUserId(2L))
                .thenReturn(Optional.of(doctor));
        when(prescriptionRepository.save(prescription))
                .thenReturn(prescription);

        Prescription result = prescriptionService.createPrescription(
                prescription, authentication);

        assertSame(prescription, result);
        verify(prescriptionRepository).save(prescription);
    }

    @Test
    void doctorShouldNotCreatePrescriptionForAnotherDoctorsAppointment() {
        User doctorUser = createUser(2L, "doctor1", User.Role.DOCTOR);

        Doctor doctor = new Doctor();
        doctor.setId(10L);

        Appointment otherAppointment = new Appointment();
        otherAppointment.setId(200L);
        otherAppointment.setDoctorId(20L);

        Prescription prescription = new Prescription();
        prescription.setAppointmentId(200L);

        when(authentication.getName()).thenReturn("doctor1");
        when(userRepository.findByUsername("doctor1"))
                .thenReturn(Optional.of(doctorUser));
        when(appointmentRepository.findById(200L))
                .thenReturn(Optional.of(otherAppointment));
        when(doctorRepository.findByUserId(2L))
                .thenReturn(Optional.of(doctor));

        assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> prescriptionService.createPrescription(
                        prescription, authentication)
        );

        verify(prescriptionRepository, never()).save(any());
    }
    @Test
    void patientShouldNotCreatePrescription() {
        User patientUser = createUser(4L, "patient1", User.Role.PATIENT);

        Appointment appointment = new Appointment();
        appointment.setId(100L);

        Prescription prescription = new Prescription();
        prescription.setAppointmentId(100L);

        when(authentication.getName()).thenReturn("patient1");
        when(userRepository.findByUsername("patient1"))
                .thenReturn(Optional.of(patientUser));
        when(appointmentRepository.findById(100L))
                .thenReturn(Optional.of(appointment));

        assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> prescriptionService.createPrescription(
                        prescription, authentication)
        );

        verify(prescriptionRepository, never()).save(any());
    }

}
