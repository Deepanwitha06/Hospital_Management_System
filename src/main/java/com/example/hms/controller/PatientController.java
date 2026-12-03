package com.example.hms.controller;

import com.example.hms.dto.PatientDto;
import com.example.hms.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing protected CRUD endpoints for patient record management
 * under {@code /api/patients}. All routes require a valid Bearer JWT.
 *
 * @author Deepanwitha
 */
@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    /**
     * Creates a new patient record.
     *
     * @param patientRequest validated patient payload
     * @return {@code 201 Created} containing the persisted patient record
     */
    @PostMapping
    public ResponseEntity<PatientDto> createPatient(
            @Valid @RequestBody PatientDto patientRequest) {
        PatientDto createdPatient = patientService.createPatientRecord(patientRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPatient);
    }

    /**
     * Lists all patient records.
     *
     * @return {@code 200 OK} with all persisted patient DTOs
     */
    @GetMapping
    public ResponseEntity<List<PatientDto>> listAllPatients() {
        List<PatientDto> patientRecords = patientService.fetchAllPatientRecords();
        return ResponseEntity.ok(patientRecords);
    }

    /**
     * Retrieves a single patient record by identifier.
     *
     * @param patientId path identifier of the patient
     * @return {@code 200 OK} with the matching patient DTO
     */
    @GetMapping("/{id}")
    public ResponseEntity<PatientDto> retrievePatientById(
            @PathVariable("id") Long patientId) {
        PatientDto patientRecord = patientService.fetchPatientRecordById(patientId);
        return ResponseEntity.ok(patientRecord);
    }

    /**
     * Updates an existing patient record by identifier.
     *
     * @param patientId      path identifier of the patient to update
     * @param patientRequest validated updated patient fields
     * @return {@code 200 OK} with the updated patient DTO
     */
    @PutMapping("/{id}")
    public ResponseEntity<PatientDto> modifyPatient(
            @PathVariable("id") Long patientId,
            @Valid @RequestBody PatientDto patientRequest) {
        PatientDto modifiedPatient = patientService.updatePatientRecord(patientId, patientRequest);
        return ResponseEntity.ok(modifiedPatient);
    }

    /**
     * Deletes an existing patient record by identifier.
     *
     * @param patientId path identifier of the patient to delete
     * @return {@code 200 OK} with a deletion confirmation message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePatientRecord(
            @PathVariable("id") Long patientId) {
        patientService.removePatientRecord(patientId);
        return ResponseEntity.ok("Patient deleted successfully");
    }
}
