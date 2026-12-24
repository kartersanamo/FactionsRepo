package com.kartersanamo.core.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.core.util.LocationUtil;
import com.kartersanamo.core.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

@CommandAlias("teleportposition|tppos")
@CommandPermission("core.commands.teleportposition")
public class TeleportPositionCommand extends BaseCommand {

    @Default
    @Syntax("<x> <y> <z> <yaw> <pitch> [world]")
    @CommandCompletion("* * * * * @worlds") // puts default completion on first five
    public void onTeleportPosition(Player player, double x, double y, double z, @Optional Float yaw, @Optional Float pitch, @Default() String worldStr) {
        World world;
        if (worldStr.isEmpty()) {
            world = player.getWorld();
        } else {
            world = Bukkit.getWorld(worldStr);
            if (world == null) {
                player.sendMessage(MessageUtil.error("Failed to find the world '%s'.", worldStr));
                return;
            }
        }

        if (yaw == null) {
            yaw = player.getLocation().getYaw();
        } else {
            yaw = ((yaw + 180) % 360 + 360) % 360 - 180; // yaw wraps around with modulo between -180 and 180
            // since we can spin freely across yaw
        }
        if (pitch == null) {
            pitch = player.getLocation().getPitch();
        } else {
            pitch = Math.clamp(pitch, -90, 90); // pitch is just clamped since you cannot view across the pitch axis
        }

        Location location = new Location(
                world, x, y, z, yaw, pitch
        );
        String readableLocation = LocationUtil.format(location);

        player.teleport(location);
        player.sendMessage(MessageUtil.prefix("You have been teleported to %s.", readableLocation));
    }
}
