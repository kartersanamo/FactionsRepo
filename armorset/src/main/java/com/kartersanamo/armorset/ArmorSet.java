package com.kartersanamo.armorset;

import lombok.Getter;
import org.bukkit.Material;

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
}
