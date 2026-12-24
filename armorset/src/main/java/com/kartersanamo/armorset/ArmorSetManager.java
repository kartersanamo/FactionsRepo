package com.kartersanamo.armorset;

import java.util.ArrayList;
import java.util.List;

public class ArmorSetManager {

    List<ArmorSet> armorSets = new ArrayList<>();

    public void register(ArmorSet set) {
        armorSets.add(set);
    }

    public int getArmorSetCount() {
        return armorSets.size();
    }
}
