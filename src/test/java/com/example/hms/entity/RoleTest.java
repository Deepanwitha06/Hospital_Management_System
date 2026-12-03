package com.example.hms.entity;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying {@link Role} enum constants, lookup resolution, and switch compatibility.
 *
 * @author Deepanwitha
 */
class RoleTest {

    @Test
    void shouldContainExactlyTwoRoles() {
        Role[] definedRoles = Role.values();

        assertEquals(2, definedRoles.length);
    }

    @Test
    void shouldContainAdminAndUserConstants() {
        List<Role> roleList = Arrays.asList(Role.values());

        assertTrue(roleList.contains(Role.ADMIN));
        assertTrue(roleList.contains(Role.USER));
    }

    @Test
    void shouldResolveAdminUsingValueOf() {
        Role resolvedRole = Role.valueOf("ADMIN");

        assertEquals(Role.ADMIN, resolvedRole);
    }

    @Test
    void shouldResolveUserUsingValueOf() {
        Role resolvedRole = Role.valueOf("USER");

        assertEquals(Role.USER, resolvedRole);
    }

    @Test
    void shouldThrowExceptionForInvalidRoleName() {
        assertThrows(IllegalArgumentException.class, () -> Role.valueOf("DOCTOR"));
    }

    @Test
    void shouldReturnExpectedEnumNamesAndOrdinals() {
        assertEquals("ADMIN", Role.ADMIN.name());
        assertEquals(0, Role.ADMIN.ordinal());

        assertEquals("USER", Role.USER.name());
        assertEquals(1, Role.USER.ordinal());
    }

    @Test
    void shouldSupportComparisonAndSwitchMapping() {
        for (Role currentRole : Role.values()) {
            String roleDescription = switch (currentRole) {
                case ADMIN -> "Administrator";
                case USER -> "Standard User";
            };
            assertNotNull(roleDescription);
        }

        assertNotSame(Role.ADMIN, Role.USER);
        assertSame(Role.ADMIN, Role.valueOf("ADMIN"));
    }
}
