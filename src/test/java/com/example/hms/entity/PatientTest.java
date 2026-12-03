package com.example.hms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Patient} verifying constructors, builder, mutators, and JPA mappings.
 *
 * @author Deepanwitha
 */
class PatientTest {

    @Test
    void shouldCreatePatientWithNoArgsConstructor() {
        Patient emptyPatient = new Patient();

        assertNull(emptyPatient.getId());
        assertNull(emptyPatient.getName());
        assertNull(emptyPatient.getAge());
        assertNull(emptyPatient.getGender());
        assertNull(emptyPatient.getDisease());
        assertNull(emptyPatient.getAddress());
        assertNull(emptyPatient.getPhoneNumber());
    }

    @Test
    void shouldCreatePatientWithAllArgsConstructor() {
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
    void shouldBuildPatientUsingBuilder() {
        Patient builtPatient = Patient.builder()
                .id(2L)
                .name("Ananya Verma")
                .age(32)
                .gender("Female")
                .disease("Asthma")
                .address("Pune")
                .phoneNumber("9988776655")
                .build();

        assertEquals(2L, builtPatient.getId());
        assertEquals("Ananya Verma", builtPatient.getName());
        assertEquals(32, builtPatient.getAge());
        assertEquals("Female", builtPatient.getGender());
        assertEquals("Asthma", builtPatient.getDisease());
        assertEquals("Pune", builtPatient.getAddress());
        assertEquals("9988776655", builtPatient.getPhoneNumber());
    }

    @Test
    void shouldSetAndGetAllPatientFields() {
        Patient patientRecord = new Patient();
        patientRecord.setId(3L);
        patientRecord.setName("Vikram Singh");
        patientRecord.setAge(45);
        patientRecord.setGender("Male");
        patientRecord.setDisease("Diabetes");
        patientRecord.setAddress("Jaipur");
        patientRecord.setPhoneNumber("9012345678");

        assertEquals(3L, patientRecord.getId());
        assertEquals("Vikram Singh", patientRecord.getName());
        assertEquals(45, patientRecord.getAge());
        assertEquals("Male", patientRecord.getGender());
        assertEquals("Diabetes", patientRecord.getDisease());
        assertEquals("Jaipur", patientRecord.getAddress());
        assertEquals("9012345678", patientRecord.getPhoneNumber());
    }

    @Test
    void shouldUpdatePatientMedicalAndContactDetails() {
        Patient patientRecord = Patient.builder()
                .id(4L)
                .name("Amit Sharma")
                .age(30)
                .gender("Male")
                .disease("Fever")
                .address("Delhi")
                .phoneNumber("9876501234")
                .build();

        patientRecord.setAge(31);
        patientRecord.setDisease("Viral Fever");
        patientRecord.setAddress("Noida");
        patientRecord.setPhoneNumber("9876509999");

        assertEquals(31, patientRecord.getAge());
        assertEquals("Viral Fever", patientRecord.getDisease());
        assertEquals("Noida", patientRecord.getAddress());
        assertEquals("9876509999", patientRecord.getPhoneNumber());
    }

    @Test
    void shouldHaveJpaEntityAndTableAnnotations() throws NoSuchFieldException {
        assertTrue(Patient.class.isAnnotationPresent(Entity.class));

        Table tableAnnotation = Patient.class.getAnnotation(Table.class);
        assertNotNull(tableAnnotation);
        assertEquals("patients", tableAnnotation.name());

        Field primaryKeyField = Patient.class.getDeclaredField("id");
        assertTrue(primaryKeyField.isAnnotationPresent(Id.class));
        GeneratedValue generatedValueAnnotation = primaryKeyField.getAnnotation(GeneratedValue.class);
        assertNotNull(generatedValueAnnotation);
        assertEquals(GenerationType.IDENTITY, generatedValueAnnotation.strategy());
    }

    @Test
    void shouldHaveExpectedColumnMappings() throws NoSuchFieldException {
        Field phoneNumberField = Patient.class.getDeclaredField("phoneNumber");
        Column phoneNumberColumn = phoneNumberField.getAnnotation(Column.class);
        assertNotNull(phoneNumberColumn);
        assertEquals("phone_number", phoneNumberColumn.name());
        assertFalse(phoneNumberColumn.nullable());
        assertEquals(15, phoneNumberColumn.length());

        Field nameField = Patient.class.getDeclaredField("name");
        Column nameColumn = nameField.getAnnotation(Column.class);
        assertNotNull(nameColumn);
        assertFalse(nameColumn.nullable());
        assertEquals(100, nameColumn.length());
    }
}
