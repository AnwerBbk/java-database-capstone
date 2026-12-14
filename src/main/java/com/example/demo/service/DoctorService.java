
package com.example.demo.service;

import com.example.demo.models.Doctor;
import com.example.demo.repository.DoctorRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Optional<Doctor> getDoctorById(Long id) {
        return doctorRepository.findById(id);
    }

    public Doctor createDoctor(Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    public Optional<Doctor> updateDoctor(Long id, Doctor updatedDoctor) {

        return doctorRepository.findById(id).map(doctor -> {

            doctor.setUserId(updatedDoctor.getUserId());
            doctor.setFirstName(updatedDoctor.getFirstName());
            doctor.setLastName(updatedDoctor.getLastName());
            doctor.setEmail(updatedDoctor.getEmail());
            doctor.setPhone(updatedDoctor.getPhone());
            doctor.setSpecialty(updatedDoctor.getSpecialty());

            return doctorRepository.save(doctor);
        });
    }

    public boolean deleteDoctor(Long id) {

        if (!doctorRepository.existsById(id)) {
            return false;
        }

        doctorRepository.deleteById(id);
        return true;
    }

    public List<Doctor> searchAvailableDoctors(
            String specialty,
            LocalDate date,
            LocalTime time) {

        return doctorRepository
                .findAvailableDoctorsBySpecialtyAndDateAndTime(
                        specialty, date, time);
    }
}
