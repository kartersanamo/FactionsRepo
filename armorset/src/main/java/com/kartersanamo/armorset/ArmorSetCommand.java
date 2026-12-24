package com.kartersanamo.armorset;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.MessageUtil;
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

    @Subcommand("give")
    @CommandPermission("armorset.command.give")
    @Syntax("<set>")
    @CommandCompletion("@armorsets")
    public void onGive(Player player, String setId) {
        ArmorSetManager armorSetManager = ArmorSetPlugin.getPlugin().getArmorSetManager();
        ArmorSet set = armorSetManager.get(setId);
        if (set == null) {
            player.sendMessage(MessageUtil.error("Unknown armor set '%s'.", setId));
            return;
        }
        set.giveFullSet(player);
        armorSetManager.refresh(player);
        player.sendMessage(MessageUtil.prefix("Gave you the %s set.", ColorUtil.translate(set.getDisplayName())));
    }
}
