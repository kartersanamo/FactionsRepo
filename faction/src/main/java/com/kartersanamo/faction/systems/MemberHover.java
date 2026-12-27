package com.kartersanamo.faction.systems;

import com.kartersanamo.core.util.TimeUtil;
import com.kartersanamo.economy.Economy;
import com.kartersanamo.faction.messages.Messages;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionPlayer;
import com.kartersanamo.rank.RankAPI;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

/**
 * Builds /f who member hover text: username, rank, balance, last seen, and power.
 */
public final class MemberHover {

    private MemberHover() {
    }

    public static BaseComponent[] line(String prefix, java.util.List<FactionPlayer> members, boolean altColors) {
        java.util.List<BaseComponent> parts = new java.util.ArrayList<>();
        if (prefix != null && !prefix.isEmpty()) {
            parts.addAll(java.util.List.of(TextComponent.fromLegacyText(prefix)));
        }
        if (members == null || members.isEmpty()) {
            parts.addAll(java.util.List.of(TextComponent.fromLegacyText(Messages.colorize("&7None"))));
            return parts.toArray(BaseComponent[]::new);
        }
        for (int i = 0; i < members.size(); i++) {
            if (i > 0) {
                parts.addAll(java.util.List.of(TextComponent.fromLegacyText(Messages.colorize("&7, "))));
            }
            parts.add(component(members.get(i), altColors));
        }
        return parts.toArray(BaseComponent[]::new);
    }

    public static TextComponent component(FactionPlayer member, boolean altColors) {
        String color = "&f";
        if (altColors) {
            color = member.isOnline() ? "&a" : "&7";
        }
        String visible = color + (altColors ? "" : member.getRole().prefix()) + member.getName();
        TextComponent component = new TextComponent(TextComponent.fromLegacyText(Messages.colorize(visible)));
        component.setHoverEvent(new HoverEvent(
                HoverEvent.Action.SHOW_TEXT,
                TextComponent.fromLegacyText(Messages.colorize(tooltip(member)))
        ));
        return component;
    }

    public static String tooltip(FactionPlayer member) {
        return String.join("\n",
                "&6&l* &eUsername: &7" + member.getName(),
                "&6&l* &eRank: &7" + RankAPI.getDisplayName(member.getUniqueId()),
                "&6&l* &eBalance: &7" + Economy.format(Economy.getBalance(member.getUniqueId())),
                "&6&l* &eLast Seen: " + lastSeen(member),
                "&6&l* &ePower: &7" + power(member)
        );
    }

    private static String lastSeen(FactionPlayer member) {
        if (member.isOnline()) {
            return "&aOnline";
        }
        OfflinePlayer offline = Bukkit.getOfflinePlayer(member.getUniqueId());
        long lastPlayed = offline.getLastPlayed();
        if (lastPlayed <= 0L) {
            return "&cUnknown";
        }
        return "&e" + TimeUtil.formatAge(lastPlayed) + " ago";
    }

    private static String power(FactionPlayer member) {
        int max = member.getRole().isAlt() ? 0 : Faction.getPowerPerMember();
        return max + "/" + max;
    }
}
