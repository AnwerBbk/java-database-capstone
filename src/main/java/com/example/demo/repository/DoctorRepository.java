
package com.example.demo.repository;

import com.example.demo.models.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByUserId(Long userId);

    @Query("""
        SELECT DISTINCT d
        FROM Doctor d, DoctorAvailability a
        WHERE a.doctorId = d.id
          AND LOWER(d.specialty) = LOWER(:specialty)
          AND a.availableDate = :date
          AND a.startTime <= :time
          AND a.endTime >= :time
        """)
    List<Doctor> findAvailableDoctorsBySpecialtyAndDateAndTime(
            @Param("specialty") String specialty,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time
    );
}
