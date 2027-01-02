package com.kartersanamo.permission.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.permission.*;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;

@CommandAlias("perm|perms|permission")
@CommandPermission("permission.admin")
public final class PermissionCommand extends BaseCommand {

    private final PermissionPlugin plugin;
    private final PermissionManager permissionManager;

    public PermissionCommand(PermissionPlugin plugin, PermissionManager permissionManager) {
        this.plugin = plugin;
        this.permissionManager = permissionManager;
    }

    private static String formatNode(String node, boolean value, String note) {
        String line = (value ? "&a+ " : "&c- ") + "&f" + node;
        if (note != null) {
            line += " &8(" + note + ")";
        }
        return PermissionMessages.color(line);
    }

    private static void sendHelp(CommandSender sender, String usage, String description) {
        sender.sendMessage(PermissionMessages.color("&e" + usage + " &8- &7" + description));
    }

    @Default
    public void onHelp(CommandSender sender) {
        PermissionMessages.info(sender, "Permission commands:");
        sendHelp(sender, "/perm ranks", "List ranks");
        sendHelp(sender, "/perm list [rank]", "List permission nodes");
        sendHelp(sender, "/perm info <player>", "Show a player's rank permissions");
        sendHelp(sender, "/perm give <rank> <permission>", "Grant a permission to a rank");
        sendHelp(sender, "/perm take <rank> <permission>", "Remove a permission from a rank");
        sendHelp(sender, "/perm deny <rank> <permission>", "Deny a permission on a rank");
        sendHelp(sender, "/perm check <player|rank> <permission>", "Check a permission");
        sendHelp(sender, "/perm clear <rank>", "Clear a rank's permission nodes");
        sendHelp(sender, "/perm reload", "Reload permission data");
        sendHelp(sender, "/permmanager", "Open the permission manager GUI");
    }

    @Subcommand("ranks")
    public void onRanks(CommandSender sender) {
        PermissionMessages.info(sender, "Ranks:");
        for (Rank rank : RankAPI.getRanks()) {
            int own = permissionManager.rankNodes(rank.id()).size();
            int effective = permissionManager.effectiveNodes(rank.id()).size();
            sender.sendMessage(PermissionMessages.color(
                    "&8- " + rank.color() + rank.displayName()
                            + " &7(" + rank.id() + ") &8- &f" + own
                            + " &7own, &f" + effective + " &7effective"
            ));
        }
    }

    @Subcommand("list|rank")
    @Syntax("[rank]")
    @CommandCompletion("@ranks")
    public void onList(CommandSender sender, @Optional String rankId) {
        if (rankId == null || rankId.isBlank()) {
            onRanks(sender);
            return;
        }
        if (!requireRank(sender, rankId)) {
            return;
        }
        Map<String, Boolean> own = permissionManager.rankNodes(rankId);
        Map<String, Boolean> effective = permissionManager.effectiveNodes(rankId);
        Rank rank = RankAPI.getRankData(rankId);
        String display = rank == null ? rankId : rank.displayName();
        PermissionMessages.info(sender, display + " permissions:");
        if (own.isEmpty()) {
            sender.sendMessage(PermissionMessages.color("&8- &7No nodes set on this rank."));
        } else {
            own.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> sender.sendMessage(formatNode(entry.getKey(), entry.getValue(), null)));
        }
        if (effective.size() > own.size()) {
            sender.sendMessage(PermissionMessages.color("&7Inherited / effective:"));
            effective.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .filter(entry -> !own.containsKey(entry.getKey()))
                    .forEach(entry -> sender.sendMessage(formatNode(entry.getKey(), entry.getValue(), "inherited")));
        }
    }

    @Subcommand("info|user")
    @Syntax("<player>")
    @CommandCompletion("@players")
    public void onInfo(CommandSender sender, String targetName) {
        UUID uuid = RankAPI.resolveUuid(targetName);
        if (uuid == null) {
            PermissionMessages.error(sender, "Could not find a player named '" + targetName + "'.");
            return;
        }
        String rankId = RankAPI.getRank(uuid);
        Rank rank = RankAPI.getRankData(rankId);
        String display = rank == null ? rankId : rank.displayName();
        PermissionMessages.info(sender, RankAPI.resolveName(uuid) + " is " + display + ".");
        onList(sender, rankId);
    }

    @Subcommand("give|add|set")
    @Syntax("<rank> <permission>")
    @CommandCompletion("@ranks @permissions")
    public void onGive(CommandSender sender, String rankId, String permission) {
        if (!requireRank(sender, rankId) || !requireNode(sender, permission)) {
            return;
        }
        if (!permissionManager.give(rankId, permission)) {
            PermissionMessages.error(sender, "Could not grant " + permission + " to " + rankId + ".");
            return;
        }
        PermissionMessages.success(sender, "Granted " + permission + " to " + rankId + ".");
    }

    @Subcommand("take|remove|unset")
    @Syntax("<rank> <permission>")
    @CommandCompletion("@ranks @permissions")
    public void onTake(CommandSender sender, String rankId, String permission) {
        if (!requireRank(sender, rankId) || !requireNode(sender, permission)) {
            return;
        }
        if (!permissionManager.rankNodes(rankId).containsKey(permission.toLowerCase())) {
            PermissionMessages.error(sender, rankId + " does not have " + permission + " set.");
            return;
        }
        if (!permissionManager.take(rankId, permission)) {
            PermissionMessages.error(sender, "Could not remove " + permission + " from " + rankId + ".");
            return;
        }
        PermissionMessages.success(sender, "Removed " + permission + " from " + rankId + ".");
    }

    @Subcommand("deny|negate")
    @Syntax("<rank> <permission>")
    @CommandCompletion("@ranks @permissions")
    public void onDeny(CommandSender sender, String rankId, String permission) {
        if (!requireRank(sender, rankId) || !requireNode(sender, permission)) {
            return;
        }
        if (!permissionManager.deny(rankId, permission)) {
            PermissionMessages.error(sender, "Could not deny " + permission + " on " + rankId + ".");
            return;
        }
        PermissionMessages.success(sender, "Denied " + permission + " on " + rankId + ".");
    }

    @Subcommand("check|test")
    @Syntax("<player|rank> <permission>")
    @CommandCompletion("@players @permissions")
    public void onCheck(CommandSender sender, String target, String permission) {
        if (!requireNode(sender, permission)) {
            return;
        }
        if (RankAPI.hasRank(target)) {
            sendCheck(sender, target, permission, permissionManager.checkRank(target, permission), true);
            return;
        }
        UUID uuid = RankAPI.resolveUuid(target);
        if (uuid == null) {
            PermissionMessages.error(sender, "Unknown rank or player '" + target + "'.");
            return;
        }
        sendCheck(sender, RankAPI.resolveName(uuid), permission, permissionManager.checkPlayer(uuid, permission), false);
        Player online = plugin.getServer().getPlayer(uuid);
        if (online != null) {
            boolean live = online.hasPermission(permission);
            PermissionMessages.info(sender, "Live Bukkit check: " + (live ? "&atrue" : "&cfalse"));
        }
    }

    @Subcommand("clear")
    @Syntax("<rank>")
    @CommandCompletion("@ranks")
    public void onClear(CommandSender sender, String rankId) {
        if (!requireRank(sender, rankId)) {
            return;
        }
        if (!permissionManager.clear(rankId)) {
            PermissionMessages.error(sender, "Could not clear permissions for " + rankId + ".");
            return;
        }
        PermissionMessages.success(sender, "Cleared permission nodes on " + rankId + ".");
    }

    @Subcommand("reload")
    public void onReload(CommandSender sender) {
        plugin.reloadPlugin();
        PermissionMessages.success(sender, "Permissions reloaded.");
    }

    private boolean requireRank(CommandSender sender, String rankId) {
        if (RankAPI.hasRank(rankId)) {
            return true;
        }
        PermissionMessages.error(sender, "Unknown rank '" + rankId + "'. Use /perm ranks.");
        return false;
    }

    private boolean requireNode(CommandSender sender, String permission) {
        if (PermissionCalculator.validNode(permission)) {
            return true;
        }
        PermissionMessages.error(sender, "Invalid permission node '" + permission + "'.");
        return false;
    }

    private void sendCheck(CommandSender sender, String target, String permission, PermissionCheck check, boolean rank) {
        String kind = rank ? "Rank" : "Player";
        if (!check.isSet()) {
            PermissionMessages.info(sender, kind + " " + target + " has " + permission + " unset.");
            return;
        }
        String value = check.allowed() ? "&atrue" : "&cfalse";
        String source = check.sourceRank() == null ? "unknown" : check.sourceRank();
        String matched = check.matchedNode() == null ? permission : check.matchedNode();
        PermissionMessages.info(
                sender,
                kind + " " + target + " has " + permission + " = " + value
                        + " &7(from " + source + ", node " + matched + ")"
        );
    }
}
