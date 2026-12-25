package com.kartersanamo.enchant;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

@Getter
public abstract class Enchant {
    public final String id;
    public final String displayName;
    public final Rarity rarity;
    public final EnchantMaterial enchantMaterial;
    public final int maxLevel;

    public Enchant(String id, String displayName, Rarity rarity, EnchantMaterial enchantMaterial, int maxLevel) {
        this.id = id;
        this.displayName = displayName;
        this.rarity = rarity;
        this.enchantMaterial = enchantMaterial;
        this.maxLevel = maxLevel;
    }

    public abstract String getDescription();

    public boolean canApply(ItemStack item) {
        return false;
    }

    public String loreLine(int level) {
        return rarity.getColor() + displayName + " " + level;
    }

    public void onHold(Player player, ItemStack item, int level) {
    }

    public void onUnhold(Player player) {
    }

    protected void onAttack(EntityDamageByEntityEvent event, Player attacker, int level) {
    }

    protected void onDefend(EntityDamageByEntityEvent event, Player victim, int level) {
    }

    protected void onBlockBreak(BlockBreakEvent event, Player player, int level) {
    }
}
