package com.kartersanamo.enchant;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@CommandAlias("enchant|enchants")
@CommandPermission("enchant.commands.enchant")
public class EnchantCommand extends BaseCommand {
    private final EnchantManager enchantManager;

    public EnchantCommand(EnchantManager enchantManager) {
        this.enchantManager = enchantManager;
    }

    @Default
    public void onEnchant(Player player) {
        // open menu
        player.sendMessage("Opening menu");
    }

    @Subcommand("add")
    @CommandCompletion("@enchant")
    @Description("Adds an enchantment to the item held")
    public void onAdd(Player player, String enchantId, @Optional Integer level) {
        Enchant enchant = enchantManager.get(enchantId);
        if (enchant == null) {
            player.sendMessage("Unknown enchantment.");
            return;
        }
        ItemStack hand = player.getItemInHand();
        if (hand == null || hand.getType() == Material.AIR) {
            player.sendMessage("Hold an item first.");
            return;
        }
        if (EnchantNBT.getLevel(hand, enchant.id) > 0) {
            player.sendMessage("That enchant is already on this item.");
            return;
        }
        int applied = level == null ? enchant.maxLevel : level;
        if (applied < 1 || applied > enchant.maxLevel) {
            player.sendMessage("Level must be between 1 and " + enchant.maxLevel + ".");
            return;
        }
        ItemStack updated = enchantManager.addToItem(hand, enchant, applied);
        if (updated == null) {
            player.sendMessage("That enchant cannot go on this item.");
            return;
        }
        player.setItemInHand(updated);
        enchantManager.refresh(player);
        player.sendMessage("Added enchantment to item");
    }

    @Subcommand("give")
    @CommandCompletion("@enchant")
    @Description("Gives an enchantment rune")
    public void onGive(Player player, String enchantId) {
        player.sendMessage("Gave enchantment run");
    }

    @Subcommand("synchand")
    @Description("Resyncs the held item to update lore")
    public void onSyncHand(Player player) {
        ItemStack updated = enchantManager.syncItem(player.getItemInHand());
        if (updated == null) {
            player.sendMessage("Hold an item first.");
            return;
        }
        player.setItemInHand(updated);
        player.sendMessage("Synced the item in your hand's lore");
    }

    @Subcommand("remove")
    @CommandCompletion("@enchant")
    @Description("Removes an enchantment from the item held")
    public void onRemove(Player player, String enchantId) {
        Enchant enchant = enchantManager.get(enchantId);
        if (enchant == null) {
            player.sendMessage("Unknown enchantment.");
            return;
        }
        ItemStack updated = enchantManager.removeFromItem(player.getItemInHand(), enchant);
        if (updated == null) {
            player.sendMessage("That item does not have this enchantment.");
            return;
        }
        player.setItemInHand(updated);
        enchantManager.refresh(player);
        player.sendMessage("Removed enchantment from item");
    }

    @Subcommand("list")
    @Description("Lists all of the registered enchantments")
    public void onList(Player player) {
        player.sendMessage("Enchantments:");
        for (Enchant enchant : enchantManager.getAll()) {
            player.sendMessage("- " + enchant.id + " (" + enchant.displayName + ")");
        }
    }

    @Subcommand("disable")
    @CommandCompletion("@enchant")
    @Description("Disables an enchantment from working")
    public void onDisable(Player player, String enchantId) {
        player.sendMessage("Disabled enchantment");
    }

    @Subcommand("enable")
    @CommandCompletion("@enchant")
    @Description("Enable an enchantment to work")
    public void onEnable(Player player, String enchantId) {
        player.sendMessage("Enabled enchantment");
    }

    @Subcommand("showactive")
    @Description("Show the active players with enchantments")
    public void onShowActive(Player player) {
        player.sendMessage("Here are the active players:");
    }
}
