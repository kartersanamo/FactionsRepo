package com.kartersanamo.enchant;

import com.kartersanamo.enchant.enchants.HasteEnchant;

public enum EnchantType {
    HASTE(new HasteEnchant());

    private final Enchant enchant;

    EnchantType(Enchant enchant) {
        this.enchant = enchant;
    }

    public Enchant enchant() {
        return enchant;
    }
}
