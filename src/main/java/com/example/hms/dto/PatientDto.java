package com.example.hms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Data transfer object representing patient demographics and diagnosis details
 * exchanged across REST API boundaries without exposing JPA entities directly.
 *
 * @author Deepanwitha
 */
public class PatientDto {

    private Long id;

    @NotBlank(message = "Patient name is required")
    private String name;

    @Min(value = 1, message = "Age must be greater than zero")
    private int age;

    @NotBlank(message = "Gender is required")
    private String gender;

    @NotBlank(message = "Disease is required")
    private String disease;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Phone number is required")
    private String phoneNumber;

    public PatientDto() {
    }

    public PatientDto(
            Long patientId,
            String fullName,
            int patientAge,
            String patientGender,
            String medicalCondition,
            String residentialAddress,
            String contactNumber) {
        this.id = patientId;
        this.name = fullName;
        this.age = patientAge;
        this.gender = patientGender;
        this.disease = medicalCondition;
        this.address = residentialAddress;
        this.phoneNumber = contactNumber;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long patientId) {
        this.id = patientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String fullName) {
        this.name = fullName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int patientAge) {
        this.age = patientAge;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String patientGender) {
        this.gender = patientGender;
    }

    public String getDisease() {
        return disease;
    }

    public void setDisease(String medicalCondition) {
        this.disease = medicalCondition;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String residentialAddress) {
        this.address = residentialAddress;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String contactNumber) {
        this.phoneNumber = contactNumber;
    }
}
