package com.example.projecthub.role.domain;

public enum RoleName {
    ROLE_USER,
    ROLE_ADMIN;

    public static final String prefix = "ROLE_";

    public static RoleName fromString(String roleName) {
        if (roleName == null) {
            throw new IllegalArgumentException("RoleName cannot be null");
        }

        String trimmedRoleName = roleName.trim();
        if (trimmedRoleName.isEmpty()) {
            throw new IllegalArgumentException("RoleName cannot be empty");
        }

        String normalizedRoleName = trimmedRoleName.toUpperCase();
        if (!normalizedRoleName.startsWith(prefix)) {
            normalizedRoleName = prefix + normalizedRoleName;
        }

        try {
            return RoleName.valueOf(normalizedRoleName);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid RoleName: " + normalizedRoleName, e);
        }
    }

    public String getRoleName() {
        return name();
    }
}
