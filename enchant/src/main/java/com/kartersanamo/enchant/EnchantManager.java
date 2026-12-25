package com.kartersanamo.enchant;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class EnchantManager {
    private final Map<String, Enchant> byId = new LinkedHashMap<>();
    private final Map<UUID, Map<String, Integer>> held = new HashMap<>();

    public void register(Enchant enchant) {
        byId.put(enchant.id, enchant);
    }

    public Enchant get(String id) {
        if (id == null) {
            return null;
        }
        return byId.get(id.toLowerCase());
    }

    public Collection<Enchant> getAll() {
        return byId.values();
    }

    public ItemStack addToItem(ItemStack item, Enchant enchant, int level) {
        if (item == null || item.getType() == Material.AIR || enchant == null || !enchant.canApply(item)) {
            return null;
        }
        if (EnchantNBT.getLevel(item, enchant.id) > 0) {
            return null;
        }
        int applied = Math.max(1, Math.min(enchant.maxLevel, level));
        return EnchantNBT.syncLore(EnchantNBT.set(item, enchant.id, applied), this);
    }

    public ItemStack removeFromItem(ItemStack item, Enchant enchant) {
        if (item == null || item.getType() == Material.AIR || enchant == null) {
            return null;
        }
        if (EnchantNBT.getLevel(item, enchant.id) <= 0) {
            return null;
        }
        return EnchantNBT.syncLore(EnchantNBT.remove(item, enchant.id), this);
    }

    public ItemStack syncItem(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return null;
        }
        return EnchantNBT.syncLore(item, this);
    }

    public void refreshLater(Player player) {
        if (player == null) {
            return;
        }
        EnchantPlugin plugin = EnchantPlugin.getPlugin();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                refresh(player);
            }
        });
    }

    public void refresh(Player player) {
        if (player == null) {
            return;
        }
        Map<String, Integer> next = EnchantNBT.getAll(player.getItemInHand());
        Map<String, Integer> previous = held.get(player.getUniqueId());
        if (next.equals(previous == null ? Map.of() : previous)) {
            return;
        }
        unhold(player, previous);
        if (next.isEmpty()) {
            held.remove(player.getUniqueId());
            return;
        }
        held.put(player.getUniqueId(), next);
        for (Map.Entry<String, Integer> entry : next.entrySet()) {
            Enchant enchant = get(entry.getKey());
            if (enchant != null) {
                enchant.onHold(player, player.getItemInHand(), entry.getValue());
            }
        }
    }

    public void refreshAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            refresh(player);
        }
    }

    public void unequip(Player player) {
        if (player == null) {
            return;
        }
        unhold(player, held.remove(player.getUniqueId()));
    }

    public void unequipAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            unequip(player);
        }
        held.clear();
    }

    private void unhold(Player player, Map<String, Integer> previous) {
        if (previous == null) {
            return;
        }
        for (String id : previous.keySet()) {
            Enchant enchant = get(id);
            if (enchant != null) {
                enchant.onUnhold(player);
            }
        }
    }
}
