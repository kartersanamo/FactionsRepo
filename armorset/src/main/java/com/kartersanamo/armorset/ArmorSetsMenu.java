package com.kartersanamo.armorset;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.ItemBuilder;
import org.bukkit.inventory.ItemStack;

public class ArmorSetsMenu extends Menu {

    private final ArmorSetManager armorSetManager;

    public ArmorSetsMenu(ArmorSetManager armorSetManager) {
        super(
                "armorSets",
                "All Available Armor Sets",
                Math.max(1, (armorSetManager.getArmorSetCount() + 8) / 9) * 9
        );
        this.armorSetManager = armorSetManager;
        build();
    }

    private void build() {
        int slot = 0;
        for (ArmorSet set : armorSetManager.armorSets) {
            ItemStack setItem = new ItemBuilder(set.getDisplayItem())
                    .name(ColorUtil.translate(set.getDisplayName()))
                    .lore(set.getDescription())
                    .glow()
                    .build();
            setItem(slot, setItem);
            slot++;
        }
    }
}
