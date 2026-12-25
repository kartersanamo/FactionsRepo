package com.kartersanamo.enchant;

import lombok.Getter;

public enum Rarity {
    COMMON("&7&l"),
    UNIQUE("&a&l"),
    RARE("&b&l"),
    MYTHIC("&a&l"),
    LEGENDARY("&6&l"),
    SOUL("&c&l"),
    CURSED("&4&l"),
    HEROIC("&d&l");

    @Getter
    private final String color;

    Rarity(String color) {
        this.color = color;
    }
}
