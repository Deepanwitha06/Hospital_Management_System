package com.example.hms.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Smoke unit tests verifying constructors, mutators, and enum contracts across domain entities.
 *
 * @author Deepanwitha
 */
class EntityTest {

    @Test
    void shouldCreateUserWithAllFields() {
        User registeredUser = new User(
                1L,
                "Admin User",
                "admin@example.com",
                "encodedPassword",
                Role.ADMIN
        );

        assertEquals(1L, registeredUser.getId());
        assertEquals("Admin User", registeredUser.getName());
        assertEquals("admin@example.com", registeredUser.getEmail());
        assertEquals("encodedPassword", registeredUser.getPassword());
        assertEquals(Role.ADMIN, registeredUser.getRole());
    }

    @Test
    void shouldUpdateUserAccountDetails() {
        User userAccount = new User();

        userAccount.setName("Test User");
        userAccount.setEmail("test@example.com");
        userAccount.setRole(Role.USER);

        assertEquals("Test User", userAccount.getName());
        assertEquals("test@example.com", userAccount.getEmail());
        assertEquals(Role.USER, userAccount.getRole());
    }

    @Test
    void shouldCreatePatientWithAllFields() {
        Patient patientRecord = new Patient(
                1L,
                "Rahul Kumar",
                27,
                "Male",
                "Fever",
                "Chennai",
                "9876543210"
        );

        assertEquals(1L, patientRecord.getId());
        assertEquals("Rahul Kumar", patientRecord.getName());
        assertEquals(27, patientRecord.getAge());
        assertEquals("Male", patientRecord.getGender());
        assertEquals("Fever", patientRecord.getDisease());
        assertEquals("Chennai", patientRecord.getAddress());
        assertEquals("9876543210", patientRecord.getPhoneNumber());
    }

    @Test
    void shouldUpdatePatientClinicalDetails() {
        Patient patientRecord = new Patient();

        patientRecord.setName("Amit Sharma");
        patientRecord.setAge(30);
        patientRecord.setDisease("Viral Fever");

        assertEquals("Amit Sharma", patientRecord.getName());
        assertEquals(30, patientRecord.getAge());
        assertEquals("Viral Fever", patientRecord.getDisease());
    }

    @Test
    void shouldExposeExpectedSystemRoles() {
        assertEquals(2, Role.values().length);
        assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
        assertEquals(Role.USER, Role.valueOf("USER"));
    }
}
