package com.example.hms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link User} verifying constructors, builder, mutators, and JPA mappings.
 *
 * @author Deepanwitha
 */
class UserTest {

    @Test
    void shouldCreateUserWithNoArgsConstructor() {
        User emptyUser = new User();

        assertNull(emptyUser.getId());
        assertNull(emptyUser.getName());
        assertNull(emptyUser.getEmail());
        assertNull(emptyUser.getPassword());
        assertNull(emptyUser.getRole());
    }

    @Test
    void shouldCreateUserWithAllArgsConstructor() {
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
    void shouldBuildUserUsingBuilder() {
        User builtUser = User.builder()
                .id(2L)
                .name("Deepanwitha")
                .email("deepanwitha@example.com")
                .password("bcryptHash123")
                .role(Role.USER)
                .build();

        assertEquals(2L, builtUser.getId());
        assertEquals("Deepanwitha", builtUser.getName());
        assertEquals("deepanwitha@example.com", builtUser.getEmail());
        assertEquals("bcryptHash123", builtUser.getPassword());
        assertEquals(Role.USER, builtUser.getRole());
    }

    @Test
    void shouldSetAndGetAllUserFields() {
        User userAccount = new User();
        userAccount.setId(3L);
        userAccount.setName("Test User");
        userAccount.setEmail("test@example.com");
        userAccount.setPassword("secretHash");
        userAccount.setRole(Role.USER);

        assertEquals(3L, userAccount.getId());
        assertEquals("Test User", userAccount.getName());
        assertEquals("test@example.com", userAccount.getEmail());
        assertEquals("secretHash", userAccount.getPassword());
        assertEquals(Role.USER, userAccount.getRole());
    }

    @Test
    void shouldUpdateUserPasswordAndRole() {
        User userAccount = User.builder()
                .id(4L)
                .name("Rohan")
                .email("rohan@example.com")
                .password("oldHash")
                .role(Role.USER)
                .build();

        userAccount.setPassword("newStrongHash");
        userAccount.setRole(Role.ADMIN);

        assertEquals("newStrongHash", userAccount.getPassword());
        assertEquals(Role.ADMIN, userAccount.getRole());
    }

    @Test
    void shouldHaveJpaEntityAndTableAnnotations() throws NoSuchFieldException {
        assertTrue(User.class.isAnnotationPresent(Entity.class));

        Table tableAnnotation = User.class.getAnnotation(Table.class);
        assertNotNull(tableAnnotation);
        assertEquals("users", tableAnnotation.name());

        Field primaryKeyField = User.class.getDeclaredField("id");
        assertTrue(primaryKeyField.isAnnotationPresent(Id.class));
        GeneratedValue generatedValueAnnotation = primaryKeyField.getAnnotation(GeneratedValue.class);
        assertNotNull(generatedValueAnnotation);
        assertEquals(GenerationType.IDENTITY, generatedValueAnnotation.strategy());
    }

    @Test
    void shouldHaveEmailUniqueAndRoleEnumStringMapping() throws NoSuchFieldException {
        Field emailField = User.class.getDeclaredField("email");
        Column emailColumn = emailField.getAnnotation(Column.class);
        assertNotNull(emailColumn);
        assertTrue(emailColumn.unique());
        assertFalse(emailColumn.nullable());
        assertEquals(150, emailColumn.length());

        Field roleField = User.class.getDeclaredField("role");
        Enumerated enumeratedAnnotation = roleField.getAnnotation(Enumerated.class);
        assertNotNull(enumeratedAnnotation);
        assertEquals(EnumType.STRING, enumeratedAnnotation.value());
    }
}
