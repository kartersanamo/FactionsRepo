package com.kartersanamo.faction.listener;

import com.kartersanamo.faction.event.faction.FactionDisbandEvent;
import com.kartersanamo.faction.menu.FactionCoreMenu;
import com.kartersanamo.faction.menu.FactionEnemyCoreMenu;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionResult;
import com.kartersanamo.faction.systems.FactionSystem;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Iterator;
import java.util.List;

public class FactionCoreListener implements Listener {
    private final FactionSystem factionSystem;

    public FactionCoreListener(FactionSystem factionSystem) {
        this.factionSystem = factionSystem;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDrop(PlayerDropItemEvent event) {
        if (!factionSystem.isCoreItem(event.getItemDrop().getItemStack())) {
            return;
        }
        event.setCancelled(true);
        Bukkit.getScheduler().runTask(factionSystem.getPlugin(), () -> {
            factionSystem.removeCoreItems(event.getPlayer());
            factionSystem.getMessages().send(event.getPlayer(), "core.cancelled");
        });
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        factionSystem.removeCoreItems(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent event) {
        event.getDrops().removeIf(factionSystem::isCoreItem);
        factionSystem.removeCoreItems(event.getEntity());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        protectCoreBlocks(event.blockList());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        protectCoreBlocks(event.blockList());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_AIR && event.hasItem() && factionSystem.isCoreItem(event.getItem())) {
            factionSystem.removeCoreItems(event.getPlayer());
            factionSystem.getMessages().send(event.getPlayer(), "core.cancelled");
            return;
        }
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }
        Faction owner = factionSystem.getFactionByCore(event.getClickedBlock().getLocation());
        if (owner == null) {
            return;
        }
        factionSystem.restoreCore(owner);
        event.setCancelled(true);
        Faction viewer = factionSystem.getFaction(event.getPlayer().getUniqueId());
        if (viewer != null && viewer.getId().equals(owner.getId())) {
            new FactionCoreMenu(factionSystem, owner).open(event.getPlayer());
        } else {
            new FactionEnemyCoreMenu(factionSystem, owner).open(event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBreak(BlockBreakEvent event) {
        if (!factionSystem.isFactionCoreBlock(event.getBlock().getLocation())) {
            return;
        }
        event.setCancelled(true);
        factionSystem.getMessages().send(event.getPlayer(), "core.cannot-break");
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlace(BlockPlaceEvent event) {
        if (!factionSystem.isCoreItem(event.getItemInHand())) {
            return;
        }
        FactionResult result = factionSystem.placeCore(event.getPlayer(), event.getBlock());
        switch (result) {
            case SUCCESS -> {
                factionSystem.getMessages().send(event.getPlayer(), "core.placed");
                Bukkit.getScheduler().runTask(factionSystem.getPlugin(), () ->
                        factionSystem.removeCoreItems(event.getPlayer()));
            }
            case NOT_IN_FACTION -> {
                event.setCancelled(true);
                factionSystem.getMessages().send(event.getPlayer(), "general.not-in-faction");
            }
            case NOT_LEADER -> {
                event.setCancelled(true);
                factionSystem.getMessages().send(event.getPlayer(), "core.leader-only");
            }
            case CORE_ALREADY_PLACED -> {
                event.setCancelled(true);
                factionSystem.getMessages().send(event.getPlayer(), "core.already-placed");
            }
            case CORE_NOT_IN_BASE, NOT_YOUR_CLAIM -> {
                event.setCancelled(true);
                factionSystem.getMessages().send(event.getPlayer(), "core.need-base-place");
            }
            default -> {
                event.setCancelled(true);
                factionSystem.getMessages().send(event.getPlayer(), "general.could-not");
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (event.getInventory().getType() == InventoryType.PLAYER || event.getInventory().getType() == InventoryType.CRAFTING) {
            return;
        }
        if (factionSystem.isCoreItem(event.getCursor()) || factionSystem.isCoreItem(event.getCurrentItem())) {
            event.setCancelled(true);
            return;
        }
        if (event.getClick() == ClickType.NUMBER_KEY) {
            ItemStack hotbar = player.getInventory().getItem(event.getHotbarButton());
            if (factionSystem.isCoreItem(hotbar)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Inventory top = event.getView().getTopInventory();
        if (top.getType() == InventoryType.PLAYER || top.getType() == InventoryType.CRAFTING) {
            return;
        }
        if (factionSystem.isCoreItem(event.getOldCursor()) || factionSystem.isCoreItem(event.getCursor())) {
            event.setCancelled(true);
            return;
        }
        for (ItemStack item : event.getNewItems().values()) {
            if (factionSystem.isCoreItem(item)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onDisband(FactionDisbandEvent event) {
        factionSystem.removePlacedCore(event.getFaction(), false);
    }

    private void protectCoreBlocks(List<Block> blocks) {
        Iterator<Block> iterator = blocks.iterator();
        while (iterator.hasNext()) {
            Block block = iterator.next();
            if (factionSystem.isFactionCoreBlock(block.getLocation())) {
                iterator.remove();
            }
        }
    }
}
