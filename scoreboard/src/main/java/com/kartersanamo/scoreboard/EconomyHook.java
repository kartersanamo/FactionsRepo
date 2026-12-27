package com.kartersanamo.scoreboard;

import com.kartersanamo.economy.Economy;
import org.bukkit.entity.Player;

final class EconomyHook {

    private EconomyHook() {
    }

    static long balance(Player player) {
        return Economy.getBalance(player);
    }
}
