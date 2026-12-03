package com.example.hms.repository;

import com.example.hms.entity.Role;
import com.example.hms.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests verifying email lookup and uniqueness checks on {@link UserRepository}.
 *
 * @author Deepanwitha
 */
@SpringBootTest
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveAndFindUserByEmail() {
        User newUser = User.builder()
                .name("Test User")
                .email("repository.test@example.com")
                .password("encodedPassword123")
                .role(Role.USER)
                .build();

        userRepository.save(newUser);

        Optional<User> matchedUser = userRepository.findByEmail("repository.test@example.com");

        assertThat(matchedUser).isPresent();
        assertThat(matchedUser.get().getName()).isEqualTo("Test User");
        assertThat(matchedUser.get().getEmail()).isEqualTo("repository.test@example.com");
        assertThat(matchedUser.get().getRole()).isEqualTo(Role.USER);
    }

    @Test
    void shouldReturnTrueWhenEmailExists() {
        User existingUser = User.builder()
                .name("Existing User")
                .email("existing.user@example.com")
                .password("encodedPassword123")
                .role(Role.USER)
                .build();

        userRepository.save(existingUser);

        boolean emailExists = userRepository.existsByEmail("existing.user@example.com");
        assertThat(emailExists).isTrue();
    }

    @Test
    void shouldReturnFalseWhenEmailDoesNotExist() {
        boolean emailExists = userRepository.existsByEmail("unknown.user@example.com");
        assertThat(emailExists).isFalse();
    }

    @Test
    void shouldReturnEmptyWhenUserEmailDoesNotExist() {
        Optional<User> missingUser = userRepository.findByEmail("missing.user@example.com");
        assertThat(missingUser).isEmpty();
    }
}
