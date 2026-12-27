package com.kartersanamo.rank;

/**
 * One rank defined in {@code plugins/Rank/config.yml}.
 */
public record Rank(
        String id,
        String displayName,
        int weight,
        String inherit,
        boolean staff,
        String prefix,
        String color
) {
}
