package com.example.hms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity mapped to the {@code patients} table storing patient demographics,
 * primary diagnosis details, and contact information.
 *
 * @author Deepanwitha
 */
@Entity
@Table(name = "patients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false, length = 20)
    private String gender;

    @Column(nullable = false, length = 255)
    private String disease;

    @Column(nullable = false, length = 255)
    private String address;

    /** Mapped explicitly to snake_case {@code phone_number} to match database naming conventions. */
    @Column(name = "phone_number", nullable = false, length = 15)
    private String phoneNumber;
}
