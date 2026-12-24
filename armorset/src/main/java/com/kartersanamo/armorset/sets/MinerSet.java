package com.kartersanamo.armorset.sets;

import com.kartersanamo.armorset.ArmorSet;
import org.bukkit.Material;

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
}
