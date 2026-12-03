package com.example.hms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity mapped to the {@code users} table representing an authenticated system account.
 * Each user is uniquely identified by {@code email}, which serves as the JWT subject principal.
 *
 * @author Deepanwitha
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    /** Unique email address used as the login identifier and JWT subject. */
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /** BCrypt-hashed credential; plaintext passwords are never persisted. */
    @Column(nullable = false)
    private String password;

    /** Persisted as enum name rather than ordinal to preserve schema stability. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;
}
