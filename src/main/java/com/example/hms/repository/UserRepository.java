package com.example.hms.repository;

import com.example.hms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for querying and persisting {@link User} accounts.
 * Derived query method names map directly to the {@code User.email} attribute.
 *
 * @author Deepanwitha
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Looks up a registered user by unique email address.
     *
     * @param emailAddress email address associated with the account
     * @return an {@link Optional} containing the matching user if present
     */
    Optional<User> findByEmail(String emailAddress);

    /**
     * Checks whether an account already exists for the specified email address.
     *
     * @param emailAddress email address to verify before registration
     * @return {@code true} if an account is already registered with this email
     */
    boolean existsByEmail(String emailAddress);
}
