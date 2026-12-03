package com.example.hms.service;

import com.example.hms.dto.PatientDto;
import com.example.hms.entity.Patient;
import com.example.hms.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link PatientService} using mocked persistence dependencies.
 *
 * @author Deepanwitha
 */
@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    private Patient samplePatientEntity;
    private PatientDto samplePatientPayload;

    @BeforeEach
    void setUpFixtures() {
        samplePatientEntity = Patient.builder()
                .id(1L)
                .name("Rahul Sharma")
                .age(25)
                .gender("Male")
                .disease("Fever")
                .address("Kolkata")
                .phoneNumber("9876543210")
                .build();

        samplePatientPayload = new PatientDto(
                1L,
                "Rahul Sharma",
                25,
                "Male",
                "Fever",
                "Kolkata",
                "9876543210"
        );
    }

    @Test
    void shouldCreatePatientRecord() {
        when(patientRepository.save(any(Patient.class)))
                .thenReturn(samplePatientEntity);

        PatientDto createdPatient = patientService.createPatientRecord(samplePatientPayload);

        assertNotNull(createdPatient);
        assertEquals(1L, createdPatient.getId());
        assertEquals("Rahul Sharma", createdPatient.getName());

        verify(patientRepository, times(1)).save(any(Patient.class));
    }

    @Test
    void shouldFetchAllPatientRecords() {
        when(patientRepository.findAll())
                .thenReturn(List.of(samplePatientEntity));

        List<PatientDto> retrievedPatients = patientService.fetchAllPatientRecords();

        assertEquals(1, retrievedPatients.size());
        assertEquals("Rahul Sharma", retrievedPatients.get(0).getName());

        verify(patientRepository, times(1)).findAll();
    }

    @Test
    void shouldFetchPatientRecordById() {
        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(samplePatientEntity));

        PatientDto retrievedPatient = patientService.fetchPatientRecordById(1L);

        assertNotNull(retrievedPatient);
        assertEquals(1L, retrievedPatient.getId());
        assertEquals("Rahul Sharma", retrievedPatient.getName());

        verify(patientRepository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowWhenFetchingMissingPatientRecord() {
        when(patientRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> patientService.fetchPatientRecordById(99L));

        verify(patientRepository, times(1)).findById(99L);
    }

    @Test
    void shouldUpdatePatientRecord() {
        samplePatientPayload.setName("Amit Sharma");

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(samplePatientEntity));

        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PatientDto modifiedPatient = patientService.updatePatientRecord(1L, samplePatientPayload);

        assertEquals("Amit Sharma", modifiedPatient.getName());

        verify(patientRepository, times(1)).findById(1L);
        verify(patientRepository, times(1)).save(any(Patient.class));
    }

    @Test
    void shouldThrowWhenUpdatingMissingPatientRecord() {
        when(patientRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> patientService.updatePatientRecord(99L, samplePatientPayload));

        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void shouldRemovePatientRecord() {
        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(samplePatientEntity));

        doNothing().when(patientRepository).delete(samplePatientEntity);

        assertDoesNotThrow(() -> patientService.removePatientRecord(1L));

        verify(patientRepository, times(1)).delete(samplePatientEntity);
    }

    @Test
    void shouldThrowWhenRemovingMissingPatientRecord() {
        when(patientRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> patientService.removePatientRecord(99L));

        verify(patientRepository, never()).delete(any(Patient.class));
    }
}
