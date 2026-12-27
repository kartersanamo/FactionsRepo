package com.kartersanamo.faction.systems;

import com.kartersanamo.core.util.TimeUtil;
import com.kartersanamo.faction.messages.Messages;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionPlayer;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.UUID;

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
                "&6&l* &eRank: &7" + rank(member),
                "&6&l* &eBalance: &7" + balance(member.getUniqueId()),
                "&6&l* &eLast Seen: " + lastSeen(member),
                "&6&l* &ePower: &7" + power(member)
        );
    }

    private static String rank(FactionPlayer member) {
        String rank = rankFromPlugin(member.getUniqueId(), member.getName());
        if (rank != null && !rank.isBlank()) {
            return pretty(rank);
        }
        rank = rankFromVault(member.getName());
        if (rank != null && !rank.isBlank()) {
            return pretty(rank);
        }
        rank = rankFromLuckPerms(member.getUniqueId());
        if (rank != null && !rank.isBlank()) {
            return pretty(rank);
        }
        Player online = member.getPlayer();
        if (online != null && online.isOp()) {
            return "OP";
        }
        return "Member";
    }

    private static String rankFromPlugin(UUID uuid, String name) {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("Rank");
        if (plugin == null || !plugin.isEnabled()) {
            return null;
        }
        Object value = invoke(plugin, "getDisplayName", uuid);
        if (value == null) {
            value = invoke(plugin, "getRank", uuid);
        }
        if (value == null) {
            value = invoke(plugin, "getRank", name);
        }
        if (value == null) {
            value = invoke(plugin, "getPrimaryGroup", uuid);
        }
        if (value == null) {
            Object api = invoke(plugin, "getApi");
            if (api == null) {
                api = invokeStatic(plugin.getClass(), "getApi");
            }
            if (api != null) {
                value = invoke(api, "getRank", uuid);
                if (value == null) {
                    value = invoke(api, "getPrimaryGroup", uuid);
                }
            }
        }
        return value == null ? null : String.valueOf(value);
    }

    private static String rankFromVault(String name) {
        try {
            Class<?> permissionClass = Class.forName("net.milkbowl.vault.permission.Permission");
            RegisteredServiceProvider<?> provider = Bukkit.getServicesManager().getRegistration(permissionClass);
            if (provider == null || provider.getProvider() == null) {
                return null;
            }
            Object permission = provider.getProvider();
            Object group = invoke(permission, "getPrimaryGroup", null, name);
            if (group == null) {
                group = invoke(permission, "getPrimaryGroup", name);
            }
            return group == null ? null : String.valueOf(group);
        } catch (ClassNotFoundException ignored) {
            return null;
        }
    }

    private static String rankFromLuckPerms(UUID uuid) {
        try {
            Class<?> provider = Class.forName("net.luckperms.api.LuckPermsProvider");
            Object api = provider.getMethod("get").invoke(null);
            Object userManager = invoke(api, "getUserManager");
            if (userManager == null) {
                return null;
            }
            Object user = invoke(userManager, "getUser", uuid);
            if (user == null) {
                return null;
            }
            Object group = invoke(user, "getPrimaryGroup");
            return group == null ? null : String.valueOf(group);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static String balance(UUID uuid) {
        Plugin economy = Bukkit.getPluginManager().getPlugin("Economy");
        if (economy == null || !economy.isEnabled()) {
            return "$0";
        }
        try {
            Class<?> api = Class.forName("com.kartersanamo.economy.Economy");
            Object amount = api.getMethod("getBalance", UUID.class).invoke(null, uuid);
            long balance = amount instanceof Number number ? number.longValue() : 0L;
            Object formatted = api.getMethod("format", long.class).invoke(null, balance);
            return formatted == null ? "$0" : String.valueOf(formatted);
        } catch (ReflectiveOperationException ignored) {
            return "$0";
        }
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

    private static String pretty(String rank) {
        String text = rank.replace('_', ' ').replace('-', ' ').trim();
        if (text.isEmpty()) {
            return "Member";
        }
        String[] parts = text.split("\\s+");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(part.substring(0, 1).toUpperCase(Locale.ROOT));
            if (part.length() > 1) {
                builder.append(part.substring(1));
            }
        }
        return builder.toString();
    }

    private static Object invoke(Object target, String method, Object... args) {
        if (target == null) {
            return null;
        }
        for (Method candidate : target.getClass().getMethods()) {
            if (!candidate.getName().equals(method) || candidate.getParameterCount() != args.length) {
                continue;
            }
            try {
                return candidate.invoke(target, args);
            } catch (ReflectiveOperationException | IllegalArgumentException ignored) {
                // Try the next overload.
            }
        }
        return null;
    }

    private static Object invokeStatic(Class<?> type, String method) {
        try {
            return type.getMethod(method).invoke(null);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }
}
