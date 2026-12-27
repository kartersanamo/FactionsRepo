package com.kartersanamo.economy;

import java.util.UUID;

public record EconomyAccount(UUID uuid, String name, long balance) {
}
