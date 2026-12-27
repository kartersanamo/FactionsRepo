package com.kartersanamo.economy;

public record EconomyLog(
        long id,
        String uuid,
        String name,
        String type,
        long amount,
        long balanceAfter,
        String reason,
        Object createdAt
) {
}
