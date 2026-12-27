package com.kartersanamo.permission;

import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissibleBase;
import org.bukkit.permissions.PermissionAttachment;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

final class PermissibleInjector {

    private final PermissionPlugin plugin;
    private final PermissionManager manager;
    private final Map<UUID, RankPermissible> injected = new ConcurrentHashMap<>();
    private final Map<UUID, PermissibleBase> previous = new ConcurrentHashMap<>();
    private boolean warned;

    PermissibleInjector(PermissionPlugin plugin, PermissionManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    private static Field permField(Object player) {
        Class<?> type = player.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField("perm");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                type = type.getSuperclass();
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static void moveAttachments(PermissibleBase from, PermissibleBase to) throws ReflectiveOperationException {
        Field attachmentsField = PermissibleBase.class.getDeclaredField("attachments");
        attachmentsField.setAccessible(true);
        List<PermissionAttachment> source = (List<PermissionAttachment>) attachmentsField.get(from);
        List<PermissionAttachment> target = (List<PermissionAttachment>) attachmentsField.get(to);
        target.addAll(source);
        source.clear();
    }

    void inject(Player player) {
        if (player == null) {
            return;
        }
        try {
            Field field = permField(player);
            if (field == null) {
                fallback(player, "Could not find the Bukkit permission field.");
                return;
            }
            Object current = field.get(player);
            if (current instanceof RankPermissible rankPermissible) {
                rankPermissible.refresh();
                return;
            }
            if (!(current instanceof PermissibleBase oldPermissible)) {
                fallback(player, "Player already has a custom permissible.");
                return;
            }

            RankPermissible next = new RankPermissible(player, manager);
            moveAttachments(oldPermissible, next);
            oldPermissible.clearPermissions();
            field.set(player, next);
            if (field.get(player) != next) {
                fallback(player, "Bukkit rejected the permission injector.");
                return;
            }
            next.recalculatePermissions();
            injected.put(player.getUniqueId(), next);
            previous.put(player.getUniqueId(), oldPermissible);
        } catch (Exception exception) {
            plugin.getLogger().log(Level.WARNING, "Could not inject permissions for " + player.getName(), exception);
            fallback(player, exception.getMessage());
        }
    }

    void uninject(Player player) {
        if (player == null) {
            return;
        }
        manager.removeAttachment(player);
        PermissibleBase original = previous.remove(player.getUniqueId());
        injected.remove(player.getUniqueId());
        if (original == null) {
            return;
        }
        try {
            Field field = permField(player);
            if (field == null) {
                return;
            }
            Object current = field.get(player);
            if (current instanceof RankPermissible rankPermissible) {
                moveAttachments(rankPermissible, original);
                rankPermissible.clearPermissions();
            }
            field.set(player, original);
            original.recalculatePermissions();
        } catch (Exception exception) {
            plugin.getLogger().log(Level.WARNING, "Could not restore permissions for " + player.getName(), exception);
        }
    }

    void refresh(Player player) {
        if (player == null) {
            return;
        }
        RankPermissible permissible = injected.get(player.getUniqueId());
        if (permissible != null) {
            permissible.refresh();
            return;
        }
        inject(player);
    }

    void uninjectAll() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            uninject(player);
        }
        injected.clear();
        previous.clear();
    }

    private void fallback(Player player, String reason) {
        if (!warned) {
            warned = true;
            plugin.getLogger().warning("Permission injection failed (" + reason + "). Using attachments instead.");
        }
        manager.applyAttachment(player);
    }
}
