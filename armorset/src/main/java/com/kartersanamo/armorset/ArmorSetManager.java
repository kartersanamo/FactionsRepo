package com.kartersanamo.armorset;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.*;

public class ArmorSetManager {
    private final Map<String, ArmorSet> byId = new LinkedHashMap<>();
    private final Map<UUID, ArmorSet> equipped = new HashMap<>();

    public void register(ArmorSet set) {
        byId.put(set.id, set);
    }

    public ArmorSet get(String id) {
        if (id == null) {
            return null;
        }
        return byId.get(id.toLowerCase());
    }

    public Collection<ArmorSet> getAll() {
        return byId.values();
    }

    public ArmorSet getEquipped(Player player) {
        if (player == null) {
            return null;
        }
        return equipped.get(player.getUniqueId());
    }

    public void refreshLater(Player player) {
        if (player == null) {
            return;
        }
        ArmorSetPlugin plugin = ArmorSetPlugin.getPlugin();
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
        ArmorSet next = detect(player);
        ArmorSet previous = equipped.get(player.getUniqueId());
        if (next == previous) {
            return;
        }
        if (previous != null) {
            previous.onUnequip(player);
        }
        if (next != null) {
            next.onEquip(player);
            equipped.put(player.getUniqueId(), next);
        } else {
            equipped.remove(player.getUniqueId());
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
        ArmorSet previous = equipped.remove(player.getUniqueId());
        if (previous != null) {
            previous.onUnequip(player);
        }
    }

    public void unequipAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            unequip(player);
        }
        equipped.clear();
    }

    public ArmorSet detect(Player player) {
        if (player == null) {
            return null;
        }
        for (ArmorSet set : byId.values()) {
            if (set.isWearingFullSet(player)) {
                return set;
            }
        }
        return null;
    }

    public void handleAttack(EntityDamageByEntityEvent event, Player attacker) {
        ArmorSet set = getEquipped(attacker);
        if (set != null) {
            set.onAttack(event, attacker);
        }
    }

    public void handleDefend(EntityDamageByEntityEvent event, Player victim) {
        ArmorSet set = getEquipped(victim);
        if (set != null) {
            set.onDefend(event, victim);
        }
    }

    public void handleBlockBreak(BlockBreakEvent event, Player player) {
        ArmorSet set = getEquipped(player);
        if (set != null) {
            set.onBlockBreak(event, player);
        }
    }
}
