package com.kartersanamo.coinflip;

import com.kartersanamo.economy.Economy;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CoinFlipManager {
    public final int MINIMUM_WAGER = 10_000;
    private final Map<UUID, CoinFlip> coinFlipMap;

    public CoinFlipManager() {
        this.coinFlipMap = new HashMap<>();
    }

    public void createNewCoinFlip(Player player, int wager, CoinFlipSide coinFlipSide) {
        CoinFlip coinFlip = new CoinFlip(
                player,
                wager,
                coinFlipSide
        );
        coinFlipMap.put(player.getUniqueId(), coinFlip);
    }

    public int cancelCoinFlip(Player player) {
        UUID uuid = player.getUniqueId();
        if (!(hasPending(uuid))) {
            return -1;
        }
        CoinFlip coinFlip = get(uuid);
        int wager = coinFlip.getWager();
        Economy.add(player, wager, "coinflip cancel");
        coinFlipMap.remove(uuid);

        return wager;
    }

    public Collection<CoinFlip> getAll() {
        return coinFlipMap.values();
    }

    public boolean hasPending(UUID uuid) {
        if (uuid == null) {
            return false;
        }
        return coinFlipMap.containsKey(uuid);
    }

    public CoinFlip get(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        return coinFlipMap.get(uuid);
    }

    public void tryAccept(CoinFlip coinFlip, HumanEntity whoClicked) {
        if (!(whoClicked instanceof Player clicker)) {
            return;
        }
        if (!(Economy.has(clicker, coinFlip.getWager()))) {
            clicker.sendMessage(CoinFlipPlugin.prefix("You do not have enough money to accept this wager!"));
            return;
        }
        if (whoClicked.getUniqueId().equals(coinFlip.getCreator().getUniqueId())) {
            clicker.sendMessage(CoinFlipPlugin.prefix("You cannot accept your own coin flip!"));
            return;
        }
        if (coinFlip.getOpponent() != null) {
            clicker.sendMessage(CoinFlipPlugin.prefix("This coin flip has already been accepted!"));
            QueueMenu menu = new QueueMenu(this);
            menu.open(clicker);
            return;
        }
        coinFlip.accept(clicker);
    }

    public int parseWager(String wagerStr) {
        if (wagerStr == null || wagerStr.isBlank()) {
            return -1;
        }

        String input = wagerStr.trim().toLowerCase();
        double multiplier = 1;

        if (input.endsWith("k")) {
            multiplier = 1_000;
            input = input.substring(0, input.length() - 1);
        } else if (input.endsWith("m")) {
            multiplier = 1_000_000;
            input = input.substring(0, input.length() - 1);
        }

        if (!input.matches("\\d+(\\.\\d+)?")) {
            return -1;
        }

        try {
            double amount = Double.parseDouble(input) * multiplier;
            long rounded = Math.round(amount);

            if (rounded <= 0 || rounded > Integer.MAX_VALUE) {
                return -1;
            }

            return (int) rounded;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public void removeCoinFlip(CoinFlip coinFlip) {
        this.coinFlipMap.remove(coinFlip.getCreator().getUniqueId());
    }
}
