package com.example.hms.entity;

/**
 * Defines authorization roles assigned to registered accounts in the Hospital Management System.
 * Stored as string names via {@link jakarta.persistence.EnumType#STRING} so adding or reordering
 * roles in the future does not corrupt persisted database values.
 *
 * @author Deepanwitha
 */
public enum Role {

    /** Administrator role with elevated system privileges. */
    ADMIN,

    /** Standard authenticated user role assigned by default on public registration. */
    USER
}
