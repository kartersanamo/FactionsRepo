package com.kartersanamo.enchant.enchants;

import com.kartersanamo.enchant.Enchant;
import com.kartersanamo.enchant.EnchantMaterial;
import com.kartersanamo.enchant.Rarity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class HasteEnchant extends Enchant {

    public HasteEnchant() {
        super(
                "haste",
                "Haste",
                Rarity.COMMON,
                EnchantMaterial.TOOL,
                3
        );
    }

    @Override
    public String getDescription() {
        return "Allow you to swing your tools faster with the power of haste.";
    }

    @Override
    public boolean canApply(ItemStack item) {
        if (item == null) {
            return false;
        }
        String name = item.getType().name();
        return name.endsWith("_PICKAXE")
                || name.endsWith("_AXE")
                || name.endsWith("_SPADE");
    }

    @Override
    public void onHold(Player player, ItemStack item, int level) {
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.FAST_DIGGING,
                Integer.MAX_VALUE,
                level - 1,
                true,
                false
        ), true);
    }

    @Override
    public void onUnhold(Player player) {
        player.removePotionEffect(PotionEffectType.FAST_DIGGING);
    }
}
