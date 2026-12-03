package com.example.hms.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link PatientDto} covering constructors, accessors, and Jakarta validation constraints.
 *
 * @author Deepanwitha
 */
class PatientDtoTest {

    private static Validator beanValidator;

    @BeforeAll
    static void initializeValidator() {
        ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
        beanValidator = validatorFactory.getValidator();
    }

    private PatientDto buildValidPatientPayload() {
        return new PatientDto(
                1L,
                "Rahul Kumar",
                28,
                "Male",
                "Fever",
                "MG Road, Bengaluru",
                "9876543210"
        );
    }

    @Test
    void shouldCreatePatientDtoWithParameterizedConstructor() {
        PatientDto patientPayload = buildValidPatientPayload();

        assertEquals(1L, patientPayload.getId());
        assertEquals("Rahul Kumar", patientPayload.getName());
        assertEquals(28, patientPayload.getAge());
        assertEquals("Male", patientPayload.getGender());
        assertEquals("Fever", patientPayload.getDisease());
        assertEquals("MG Road, Bengaluru", patientPayload.getAddress());
        assertEquals("9876543210", patientPayload.getPhoneNumber());
    }

    @Test
    void shouldSetAndGetAllFieldsUsingNoArgsConstructor() {
        PatientDto patientPayload = new PatientDto();
        patientPayload.setId(2L);
        patientPayload.setName("Priya Sharma");
        patientPayload.setAge(25);
        patientPayload.setGender("Female");
        patientPayload.setDisease("Migraine");
        patientPayload.setAddress("Park Street, Kolkata");
        patientPayload.setPhoneNumber("9123456789");

        assertEquals(2L, patientPayload.getId());
        assertEquals("Priya Sharma", patientPayload.getName());
        assertEquals(25, patientPayload.getAge());
        assertEquals("Female", patientPayload.getGender());
        assertEquals("Migraine", patientPayload.getDisease());
        assertEquals("Park Street, Kolkata", patientPayload.getAddress());
        assertEquals("9123456789", patientPayload.getPhoneNumber());
    }

    @Test
    void shouldPassValidationForValidPatientDto() {
        PatientDto patientPayload = buildValidPatientPayload();
        patientPayload.setId(null);

        Set<ConstraintViolation<PatientDto>> violations = beanValidator.validate(patientPayload);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldFailValidationWhenNameIsBlank() {
        PatientDto patientPayload = buildValidPatientPayload();
        patientPayload.setName("  ");

        Set<ConstraintViolation<PatientDto>> violations = beanValidator.validate(patientPayload);

        assertEquals(1, violations.size());
        assertEquals("Patient name is required", violations.iterator().next().getMessage());
    }

    @Test
    void shouldFailValidationWhenAgeIsLessThanOne() {
        PatientDto patientPayload = buildValidPatientPayload();
        patientPayload.setAge(0);

        Set<ConstraintViolation<PatientDto>> violations = beanValidator.validate(patientPayload);

        assertEquals(1, violations.size());
        assertEquals("Age must be greater than zero", violations.iterator().next().getMessage());
    }

    @Test
    void shouldFailValidationWhenGenderOrDiseaseIsBlank() {
        PatientDto patientPayload = buildValidPatientPayload();
        patientPayload.setGender("");
        patientPayload.setDisease(null);

        Set<ConstraintViolation<PatientDto>> violations = beanValidator.validate(patientPayload);

        assertEquals(2, violations.size());
        assertTrue(violations.stream().anyMatch(violation -> violation.getMessage().equals("Gender is required")));
        assertTrue(violations.stream().anyMatch(violation -> violation.getMessage().equals("Disease is required")));
    }

    @Test
    void shouldFailValidationWhenAddressOrPhoneNumberIsBlank() {
        PatientDto patientPayload = buildValidPatientPayload();
        patientPayload.setAddress("");
        patientPayload.setPhoneNumber("   ");

        Set<ConstraintViolation<PatientDto>> violations = beanValidator.validate(patientPayload);

        assertEquals(2, violations.size());
        assertTrue(violations.stream().anyMatch(violation -> violation.getMessage().equals("Address is required")));
        assertTrue(violations.stream().anyMatch(violation -> violation.getMessage().equals("Phone number is required")));
    }
}
