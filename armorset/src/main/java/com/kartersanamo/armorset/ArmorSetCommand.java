package com.kartersanamo.armorset;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import com.kartersanamo.core.menu.Menu;
import org.bukkit.entity.Player;

@CommandAlias("armorset|armorsets")
@CommandPermission("armorset.command.armorset")
public class ArmorSetCommand extends BaseCommand {

    @Default
    public void onArmorSet(Player player) {
        ArmorSetManager armorSetManager = ArmorSetPlugin.getPlugin().getArmorSetManager();
        Menu armorSetsMenu = new ArmorSetsMenu(armorSetManager);
        armorSetsMenu.open(player);
    }
}
