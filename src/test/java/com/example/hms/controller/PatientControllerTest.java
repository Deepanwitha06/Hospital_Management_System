package com.example.hms.controller;

import com.example.hms.dto.PatientDto;
import com.example.hms.service.PatientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link PatientController} verifying REST endpoint responses and
 * delegation to {@link PatientService}.
 *
 * @author Deepanwitha
 */
@ExtendWith(MockitoExtension.class)
class PatientControllerTest {

    @Mock
    private PatientService patientService;

    @InjectMocks
    private PatientController patientController;

    private PatientDto samplePatientPayload;

    @BeforeEach
    void setUpFixtures() {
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
    void shouldCreatePatientAndReturnCreatedStatus() {
        when(patientService.createPatientRecord(samplePatientPayload))
                .thenReturn(samplePatientPayload);

        ResponseEntity<PatientDto> httpResponse = patientController.createPatient(samplePatientPayload);

        assertEquals(HttpStatus.CREATED, httpResponse.getStatusCode());
        assertNotNull(httpResponse.getBody());
        assertEquals("Rahul Sharma", httpResponse.getBody().getName());

        verify(patientService, times(1)).createPatientRecord(samplePatientPayload);
    }

    @Test
    void shouldReturnAllPatientRecords() {
        when(patientService.fetchAllPatientRecords())
                .thenReturn(List.of(samplePatientPayload));

        ResponseEntity<List<PatientDto>> httpResponse = patientController.listAllPatients();

        assertEquals(HttpStatus.OK, httpResponse.getStatusCode());
        assertNotNull(httpResponse.getBody());
        assertEquals(1, httpResponse.getBody().size());

        verify(patientService, times(1)).fetchAllPatientRecords();
    }

    @Test
    void shouldRetrievePatientRecordById() {
        when(patientService.fetchPatientRecordById(1L))
                .thenReturn(samplePatientPayload);

        ResponseEntity<PatientDto> httpResponse = patientController.retrievePatientById(1L);

        assertEquals(HttpStatus.OK, httpResponse.getStatusCode());
        assertNotNull(httpResponse.getBody());
        assertEquals(1L, httpResponse.getBody().getId());

        verify(patientService, times(1)).fetchPatientRecordById(1L);
    }

    @Test
    void shouldUpdatePatientRecord() {
        samplePatientPayload.setName("Amit Sharma");

        when(patientService.updatePatientRecord(1L, samplePatientPayload))
                .thenReturn(samplePatientPayload);

        ResponseEntity<PatientDto> httpResponse = patientController.modifyPatient(1L, samplePatientPayload);

        assertEquals(HttpStatus.OK, httpResponse.getStatusCode());
        assertNotNull(httpResponse.getBody());
        assertEquals("Amit Sharma", httpResponse.getBody().getName());

        verify(patientService, times(1)).updatePatientRecord(1L, samplePatientPayload);
    }

    @Test
    void shouldDeletePatientRecord() {
        doNothing().when(patientService).removePatientRecord(1L);

        ResponseEntity<String> httpResponse = patientController.deletePatientRecord(1L);

        assertEquals(HttpStatus.OK, httpResponse.getStatusCode());
        assertEquals("Patient deleted successfully", httpResponse.getBody());

        verify(patientService, times(1)).removePatientRecord(1L);
    }
}
