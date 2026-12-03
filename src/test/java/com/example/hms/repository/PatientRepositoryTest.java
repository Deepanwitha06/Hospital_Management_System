package com.example.hms.repository;

import com.example.hms.entity.Patient;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests verifying JPA persistence, retrieval, updates, and deletion
 * through {@link PatientRepository}.
 *
 * @author Deepanwitha
 */
@SpringBootTest
@Transactional
class PatientRepositoryTest {

    @Autowired
    private PatientRepository patientRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldSavePatient() {
        Patient patientRecord = buildSamplePatient();

        Patient persistedPatient = patientRepository.save(patientRecord);

        assertThat(persistedPatient.getId()).isNotNull();
        assertThat(persistedPatient.getName()).isEqualTo("Test Patient");
        assertThat(persistedPatient.getAge()).isEqualTo(35);
    }

    @Test
    void shouldFindPatientById() {
        Patient persistedPatient = patientRepository.saveAndFlush(buildSamplePatient());
        Long persistedPatientId = persistedPatient.getId();

        // Evict first-level cache to ensure the subsequent lookup queries the database
        entityManager.clear();

        Optional<Patient> retrievedPatient = patientRepository.findById(persistedPatientId);

        assertThat(retrievedPatient).isPresent();
        assertThat(retrievedPatient.get().getName()).isEqualTo("Test Patient");
        assertThat(retrievedPatient.get().getDisease()).isEqualTo("Fever");
    }

    @Test
    void shouldUpdatePatient() {
        Patient persistedPatient = patientRepository.saveAndFlush(buildSamplePatient());
        Long persistedPatientId = persistedPatient.getId();

        entityManager.clear();

        Patient loadedPatient = patientRepository.findById(persistedPatientId)
                .orElseThrow();
        loadedPatient.setName("Updated Patient");
        loadedPatient.setAge(40);

        patientRepository.saveAndFlush(loadedPatient);
        entityManager.clear();

        Patient reloadedPatient = patientRepository.findById(persistedPatientId)
                .orElseThrow();

        assertThat(reloadedPatient.getName()).isEqualTo("Updated Patient");
        assertThat(reloadedPatient.getAge()).isEqualTo(40);
    }

    @Test
    void shouldDeletePatient() {
        Patient persistedPatient = patientRepository.saveAndFlush(buildSamplePatient());
        Long persistedPatientId = persistedPatient.getId();

        patientRepository.deleteById(persistedPatientId);
        patientRepository.flush();

        Optional<Patient> deletedLookup = patientRepository.findById(persistedPatientId);
        assertThat(deletedLookup).isEmpty();
    }

    private Patient buildSamplePatient() {
        return Patient.builder()
                .name("Test Patient")
                .age(35)
                .gender("Male")
                .disease("Fever")
                .address("Chennai")
                .phoneNumber("9876543210")
                .build();
    }
}
