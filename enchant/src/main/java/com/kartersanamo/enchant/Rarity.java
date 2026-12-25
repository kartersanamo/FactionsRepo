package com.kartersanamo.enchant;

import lombok.Getter;

public enum Rarity {
    COMMON("&7&l&n"),
    UNIQUE("&a&l&n"),
    RARE("&b&l&n"),
    MYTHIC("&a&l&n"),
    LEGENDARY("&6&l&n"),
    SOUL("&c&l&n"),
    CURSED("&4&l&n"),
    HEROIC("&d&l&n");

    @Getter
    private final String color;

    Rarity(String color) {
        this.color = color;
    }
}
