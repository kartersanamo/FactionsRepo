package com.kartersanamo.armorset.sets;

import com.kartersanamo.armorset.ArmorSet;
import org.bukkit.Material;

public class SpeedsterSet extends ArmorSet {
    public SpeedsterSet() {
        super("speedster",
                "&b&lSpeedster",
                Material.FEATHER
        );
    }

    @Override
    public String getDescription() {
        return "A super fast speedy set!" +
                "- sanamo";
    }
}
