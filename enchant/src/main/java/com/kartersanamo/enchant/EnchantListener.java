package com.kartersanamo.enchant;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.*;

public class EnchantListener implements Listener {

    private final EnchantManager enchantManager;

    public EnchantListener(EnchantManager enchantManager) {
        this.enchantManager = enchantManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        enchantManager.refreshLater(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        enchantManager.unequip(event.getPlayer());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        enchantManager.refreshLater(event.getEntity());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        enchantManager.refreshLater(event.getPlayer());
    }

    @EventHandler
    public void onHeld(PlayerItemHeldEvent event) {
        enchantManager.refreshLater(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            enchantManager.refreshLater(player);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            enchantManager.refreshLater(player);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player player) {
            enchantManager.refreshLater(player);
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        enchantManager.refreshLater(event.getPlayer());
    }

    @EventHandler
    public void onItemBreak(PlayerItemBreakEvent event) {
        enchantManager.refreshLater(event.getPlayer());
    }
}
