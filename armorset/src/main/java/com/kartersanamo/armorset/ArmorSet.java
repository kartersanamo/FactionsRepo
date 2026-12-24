package com.kartersanamo.armorset;

import com.kartersanamo.core.item.NBTUtils;
import com.kartersanamo.core.util.ItemBuilder;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

public abstract class ArmorSet {

    public final String id; // we use this for nbt too
    @Getter
    public final String displayName;
    @Getter
    public final Material displayItem;

    public ArmorSet(String id, String displayName, Material displayItem) {
        this.id = id;
        this.displayName = displayName;
        this.displayItem = displayItem;
    }

    public abstract String getDescription();

    public ItemStack createHelmet() {
        return createPiece(helmetMaterial(), "Helmet");
    }

    public ItemStack createChestplate() {
        return createPiece(chestplateMaterial(), "Chestplate");
    }

    public ItemStack createLeggings() {
        return createPiece(leggingsMaterial(), "Leggings");
    }

    public ItemStack createBoots() {
        return createPiece(bootsMaterial(), "Boots");
    }

    public void giveFullSet(Player player) {
        player.getInventory().setHelmet(createHelmet());
        player.getInventory().setChestplate(createChestplate());
        player.getInventory().setLeggings(createLeggings());
        player.getInventory().setBoots(createBoots());
    }

    public boolean isWearingFullSet(Player player) {
        return matches(player.getInventory().getHelmet())
                && matches(player.getInventory().getChestplate())
                && matches(player.getInventory().getLeggings())
                && matches(player.getInventory().getBoots());
    }

    public boolean matches(ItemStack item) {
        return NBTUtils.is(item, id);
    }

    protected Material helmetMaterial() {
        return Material.DIAMOND_HELMET;
    }

    protected Material chestplateMaterial() {
        return Material.DIAMOND_CHESTPLATE;
    }

    protected Material leggingsMaterial() {
        return Material.DIAMOND_LEGGINGS;
    }

    protected Material bootsMaterial() {
        return Material.DIAMOND_BOOTS;
    }

    protected ItemStack createPiece(Material material, String pieceName) {
        ItemStack item = new ItemBuilder(material)
                .name(displayName + " " + pieceName)
                .lore(getDescription())
                .build();
        return NBTUtils.tag(item, id);
    }

    protected void onEquip(Player player) {
    }

    protected void onUnequip(Player player) {
    }

    protected void onAttack(EntityDamageByEntityEvent event, Player attacker) {
    }

    protected void onDefend(EntityDamageByEntityEvent event, Player victim) {
    }

    protected void onBlockBreak(BlockBreakEvent event, Player player) {
    }
}