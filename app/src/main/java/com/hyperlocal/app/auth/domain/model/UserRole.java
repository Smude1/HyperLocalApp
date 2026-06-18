package com.hyperlocal.app.auth.domain.model;

/**
 * Mirrors the "role" claim returned by the backend in the JWT / login response.
 * Drives which navigation graph and which set of fragments/activities the
 * app shows after authentication.
 */
public enum UserRole {
    CUSTOMER,
    PROVIDER;

    /**
     * Backend may send role as a lowercase or mixed-case string; this makes
     * parsing forgiving instead of throwing IllegalArgumentException on a
     * case mismatch.
     */
    public static UserRole fromString(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Role string is null");
        }
        return UserRole.valueOf(raw.trim().toUpperCase());
    }
}
