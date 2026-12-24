package com.kartersanamo.armorset.sets;

import com.kartersanamo.armorset.ArmorSet;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class SpeedsterSet extends ArmorSet {
    public SpeedsterSet() {
        super("speedster",
                "&b&lSpeedster",
                Material.FEATHER
        );
    }

    @Override
    public String getDescription() {
        return "&7Full set: Speed II";
    }

    @Override
    protected void onEquip(Player player) {
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.SPEED, Integer.MAX_VALUE, 1, true, false
        ), true);
    }

    @Override
    protected void onUnequip(Player player) {
        player.removePotionEffect(PotionEffectType.SPEED);
    }
}