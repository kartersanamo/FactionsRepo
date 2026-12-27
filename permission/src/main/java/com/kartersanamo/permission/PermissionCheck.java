package com.kartersanamo.permission;

/**
 * Result of a rank permission lookup before Bukkit defaults are applied.
 */
public record PermissionCheck(Boolean value, String sourceRank, String matchedNode) {

    public static PermissionCheck unset() {
        return new PermissionCheck(null, null, null);
    }

    public boolean isSet() {
        return value != null;
    }

    public boolean allowed() {
        return Boolean.TRUE.equals(value);
    }
}
