package com.example.hms.repository;

import com.example.hms.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository providing CRUD and persistence operations for {@link Patient} records.
 *
 * @author Deepanwitha
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
}
