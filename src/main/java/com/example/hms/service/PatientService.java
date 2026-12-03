package com.example.hms.service;

import com.example.hms.dto.PatientDto;
import com.example.hms.entity.Patient;
import com.example.hms.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Application service encapsulating patient lifecycle business logic and
 * DTO-to-entity mapping for patient records.
 *
 * @author Deepanwitha
 */
@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    /**
     * Persists a new patient record and returns the saved representation including its generated ID.
     *
     * @param patientRequest validated patient payload submitted by the client
     * @return persisted patient data transfer object
     */
    public PatientDto createPatientRecord(PatientDto patientRequest) {
        Patient newPatientEntity = mapDtoToEntity(patientRequest);
        Patient savedPatientEntity = patientRepository.save(newPatientEntity);
        return mapEntityToDto(savedPatientEntity);
    }

    /**
     * Fetches all patient records currently stored in the database.
     *
     * @return immutable list of mapped patient DTOs
     */
    public List<PatientDto> fetchAllPatientRecords() {
        return patientRepository.findAll()
                .stream()
                .map(this::mapEntityToDto)
                .toList();
    }

    /**
     * Retrieves a single patient record by primary key.
     *
     * @param patientId unique identifier of the patient
     * @return matching patient DTO
     * @throws IllegalArgumentException if no patient exists with {@code patientId}
     */
    public PatientDto fetchPatientRecordById(Long patientId) {
        Patient patientEntity = findPatientOrThrow(patientId);
        return mapEntityToDto(patientEntity);
    }

    /**
     * Updates an existing patient's demographic and clinical attributes.
     *
     * @param patientId      identifier of the patient record to update
     * @param patientRequest updated patient fields
     * @return updated patient DTO
     * @throws IllegalArgumentException if no patient exists with {@code patientId}
     */
    public PatientDto updatePatientRecord(Long patientId, PatientDto patientRequest) {
        Patient existingPatientEntity = findPatientOrThrow(patientId);
        applyPatientFields(existingPatientEntity, patientRequest);

        Patient updatedPatientEntity = patientRepository.save(existingPatientEntity);
        return mapEntityToDto(updatedPatientEntity);
    }

    /**
     * Removes a patient record after verifying that it exists.
     *
     * @param patientId identifier of the patient record to delete
     * @throws IllegalArgumentException if no patient exists with {@code patientId}
     */
    public void removePatientRecord(Long patientId) {
        Patient existingPatientEntity = findPatientOrThrow(patientId);
        patientRepository.delete(existingPatientEntity);
    }

    /** Shared lookup guard to keep not-found error handling consistent across operations. */
    private Patient findPatientOrThrow(Long patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Patient not found with ID: " + patientId));
    }

    private Patient mapDtoToEntity(PatientDto patientRequest) {
        Patient patientEntity = new Patient();
        applyPatientFields(patientEntity, patientRequest);
        return patientEntity;
    }

    /** Copies mutable patient attributes from DTO to entity so create and update stay in sync. */
    private void applyPatientFields(Patient targetEntity, PatientDto sourceRequest) {
        targetEntity.setName(sourceRequest.getName());
        targetEntity.setAge(sourceRequest.getAge());
        targetEntity.setGender(sourceRequest.getGender());
        targetEntity.setDisease(sourceRequest.getDisease());
        targetEntity.setAddress(sourceRequest.getAddress());
        targetEntity.setPhoneNumber(sourceRequest.getPhoneNumber());
    }

    private PatientDto mapEntityToDto(Patient patientEntity) {
        return new PatientDto(
                patientEntity.getId(),
                patientEntity.getName(),
                patientEntity.getAge(),
                patientEntity.getGender(),
                patientEntity.getDisease(),
                patientEntity.getAddress(),
                patientEntity.getPhoneNumber()
        );
    }
}
