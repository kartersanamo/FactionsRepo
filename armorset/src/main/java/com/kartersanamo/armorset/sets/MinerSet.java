package com.kartersanamo.armorset.sets;

import com.kartersanamo.armorset.ArmorSet;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class MinerSet extends ArmorSet {
    public MinerSet() {
        super(
                "miner",
                "&6&lMiner",
                Material.DIAMOND_PICKAXE
        );
    }

    @Override
    public String getDescription() {
        return "The best miner of them all" +
                "- sanamo";
    }

    @Override
    protected void onEquip(Player player) {
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.FAST_DIGGING, Integer.MAX_VALUE, 2, true, false
        ), true);
    }

    @Override
    protected void onUnequip(Player player) {
        player.removePotionEffect(PotionEffectType.FAST_DIGGING);
    }
}
