
package com.example.demo.service;

import com.example.demo.models.Appointment;
import com.example.demo.models.User;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class AppointmentServiceTest {

    private AppointmentRepository appointmentRepository;
    private UserRepository userRepository;
    private PatientRepository patientRepository;
    private DoctorRepository doctorRepository;

    private AppointmentService appointmentService;

    @BeforeEach
    void setUp() {
        appointmentRepository = mock(AppointmentRepository.class);
        userRepository = mock(UserRepository.class);
        patientRepository = mock(PatientRepository.class);
        doctorRepository = mock(DoctorRepository.class);

        appointmentService = new AppointmentService(
                appointmentRepository,
                userRepository,
                patientRepository,
                doctorRepository
        );
    }

    @Test
    void adminShouldSeeAllAppointments() {
        Authentication authentication = mock(Authentication.class);
        User admin = mock(User.class);

        Appointment appointment1 = mock(Appointment.class);
        Appointment appointment2 = mock(Appointment.class);
        List<Appointment> appointments = List.of(appointment1, appointment2);

        when(authentication.getName()).thenReturn("admin");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(admin.getRole()).thenReturn(User.Role.ADMIN);
        when(appointmentRepository.findAll()).thenReturn(appointments);

        List<Appointment> result =
                appointmentService.getAllAppointments(authentication);

        assertEquals(2, result.size());
        assertEquals(appointments, result);

        verify(appointmentRepository).findAll();
    }

    @Test
    void patientShouldSeeOnlyTheirOwnAppointments() {
        Authentication authentication = mock(Authentication.class);
        User patientUser = mock(User.class);
        com.example.demo.models.Patient patient =
                mock(com.example.demo.models.Patient.class);

        Appointment ownAppointment = mock(Appointment.class);
        List<Appointment> appointments = List.of(ownAppointment);

        when(authentication.getName()).thenReturn("patient1");
        when(userRepository.findByUsername("patient1"))
                .thenReturn(Optional.of(patientUser));
        when(patientUser.getRole()).thenReturn(User.Role.PATIENT);
        when(patientUser.getId()).thenReturn(4L);
        when(patientRepository.findByUserId(4L))
                .thenReturn(Optional.of(patient));
        when(patient.getId()).thenReturn(1L);
        when(appointmentRepository.findByPatientId(1L))
                .thenReturn(appointments);

        List<Appointment> result =
                appointmentService.getAllAppointments(authentication);

        assertEquals(1, result.size());
        assertEquals(appointments, result);

        verify(appointmentRepository).findByPatientId(1L);
        verify(appointmentRepository, never()).findAll();
    }

    @Test
    void doctorShouldSeeOnlyTheirOwnAppointments() {
        Authentication authentication = mock(Authentication.class);
        User doctorUser = mock(User.class);
        com.example.demo.models.Doctor doctor =
                mock(com.example.demo.models.Doctor.class);

        Appointment ownAppointment = mock(Appointment.class);
        List<Appointment> appointments = List.of(ownAppointment);

        when(authentication.getName()).thenReturn("doctor1");
        when(userRepository.findByUsername("doctor1"))
                .thenReturn(Optional.of(doctorUser));
        when(doctorUser.getRole()).thenReturn(User.Role.DOCTOR);
        when(doctorUser.getId()).thenReturn(2L);
        when(doctorRepository.findByUserId(2L))
                .thenReturn(Optional.of(doctor));
        when(doctor.getId()).thenReturn(1L);
        when(appointmentRepository.findByDoctorId(1L))
                .thenReturn(appointments);

        List<Appointment> result =
                appointmentService.getAllAppointments(authentication);

        assertEquals(1, result.size());
        assertEquals(appointments, result);

        verify(appointmentRepository).findByDoctorId(1L);
        verify(appointmentRepository, never()).findAll();
    }

    @Test
    void patientShouldNotAccessAnotherPatientsAppointment() {
        Authentication authentication = mock(Authentication.class);
        User patientUser = mock(User.class);
        com.example.demo.models.Patient patient =
                mock(com.example.demo.models.Patient.class);
        Appointment anotherPatientsAppointment = mock(Appointment.class);

        when(authentication.getName()).thenReturn("patient1");
        when(userRepository.findByUsername("patient1"))
                .thenReturn(Optional.of(patientUser));
        when(patientUser.getRole()).thenReturn(User.Role.PATIENT);
        when(patientUser.getId()).thenReturn(4L);
        when(patientRepository.findByUserId(4L))
                .thenReturn(Optional.of(patient));
        when(patient.getId()).thenReturn(1L);

        when(appointmentRepository.findById(10L))
                .thenReturn(Optional.of(anotherPatientsAppointment));
        when(anotherPatientsAppointment.getPatientId()).thenReturn(2L);

        Optional<Appointment> result =
                appointmentService.getAppointmentById(10L, authentication);

        assertEquals(true, result.isEmpty());

        verify(appointmentRepository).findById(10L);
    }

    @Test
    void doctorShouldNotAccessAnotherDoctorsAppointment() {
        Authentication authentication = mock(Authentication.class);
        User doctorUser = mock(User.class);
        com.example.demo.models.Doctor doctor =
                mock(com.example.demo.models.Doctor.class);
        Appointment anotherDoctorsAppointment = mock(Appointment.class);

        when(authentication.getName()).thenReturn("doctor1");
        when(userRepository.findByUsername("doctor1"))
                .thenReturn(Optional.of(doctorUser));
        when(doctorUser.getRole()).thenReturn(User.Role.DOCTOR);
        when(doctorUser.getId()).thenReturn(2L);
        when(doctorRepository.findByUserId(2L))
                .thenReturn(Optional.of(doctor));
        when(doctor.getId()).thenReturn(1L);

        when(appointmentRepository.findById(10L))
                .thenReturn(Optional.of(anotherDoctorsAppointment));
        when(anotherDoctorsAppointment.getDoctorId()).thenReturn(2L);

        Optional<Appointment> result =
                appointmentService.getAppointmentById(10L, authentication);

        assertEquals(true, result.isEmpty());

        verify(appointmentRepository).findById(10L);
    }

    @Test
    void patientShouldCreateAppointmentForHimselfOnly() {
        Authentication authentication = mock(Authentication.class);
        User patientUser = mock(User.class);
        com.example.demo.models.Patient patient =
                mock(com.example.demo.models.Patient.class);
        Appointment appointment = mock(Appointment.class);

        when(authentication.getName()).thenReturn("patient1");
        when(userRepository.findByUsername("patient1"))
                .thenReturn(Optional.of(patientUser));
        when(patientUser.getRole()).thenReturn(User.Role.PATIENT);
        when(patientUser.getId()).thenReturn(4L);
        when(patientRepository.findByUserId(4L))
                .thenReturn(Optional.of(patient));
        when(patient.getId()).thenReturn(1L);

        when(appointment.getDoctorId()).thenReturn(1L);
        when(doctorRepository.existsById(1L)).thenReturn(true);
        when(appointmentRepository.save(appointment)).thenReturn(appointment);

        appointmentService.createAppointment(appointment, authentication);

        verify(appointment).setPatientId(1L);
        verify(appointment, never()).setPatientId(2L);
        verify(appointmentRepository).save(appointment);
    }

    @Test
    void doctorShouldNotChangeAppointmentOwnership() {
        Authentication authentication = mock(Authentication.class);
        User doctorUser = mock(User.class);
        com.example.demo.models.Doctor doctor =
                mock(com.example.demo.models.Doctor.class);

        Appointment existingAppointment =
                new Appointment(10L, 1L, 1L, null, null, "CONFIRMED", "Old reason");

        Appointment updatedAppointment =
                new Appointment(null, 2L, 2L, null, null, "CANCELLED", "Updated reason");

        when(authentication.getName()).thenReturn("doctor1");
        when(userRepository.findByUsername("doctor1"))
                .thenReturn(Optional.of(doctorUser));
        when(doctorUser.getRole()).thenReturn(User.Role.DOCTOR);
        when(doctorUser.getId()).thenReturn(2L);
        when(doctorRepository.findByUserId(2L))
                .thenReturn(Optional.of(doctor));
        when(doctor.getId()).thenReturn(1L);

        when(appointmentRepository.findById(10L))
                .thenReturn(Optional.of(existingAppointment));
        when(appointmentRepository.save(existingAppointment))
                .thenReturn(existingAppointment);

        Optional<Appointment> result =
                appointmentService.updateAppointment(
                        10L, updatedAppointment, authentication
                );

        assertEquals(true, result.isPresent());
        assertEquals(1L, result.get().getPatientId());
        assertEquals(1L, result.get().getDoctorId());
        assertEquals("CANCELLED", result.get().getStatus());
        assertEquals("Updated reason", result.get().getReason());

        verify(appointmentRepository).save(existingAppointment);
    }
}
