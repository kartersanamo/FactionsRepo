package com.kartersanamo.permission;

import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissibleBase;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachmentInfo;

final class RankPermissible extends PermissibleBase {

    private final Player player;
    private final PermissionManager manager;

    RankPermissible(Player player, PermissionManager manager) {
        super(player);
        this.player = player;
        this.manager = manager;
    }

    void refresh() {
        recalculatePermissions();
    }

    @Override
    public boolean isPermissionSet(String permission) {
        if (manager.rankCheck(player, permission).isSet()) {
            return true;
        }
        return super.isPermissionSet(permission);
    }

    @Override
    public boolean isPermissionSet(Permission permission) {
        return permission != null && isPermissionSet(permission.getName());
    }

    @Override
    public boolean hasPermission(String permission) {
        PermissionCheck check = manager.rankCheck(player, permission);
        if (check.isSet()) {
            return check.allowed();
        }
        return super.hasPermission(permission);
    }

    @Override
    public boolean hasPermission(Permission permission) {
        if (permission == null) {
            return false;
        }
        PermissionCheck check = manager.rankCheck(player, permission.getName());
        if (check.isSet()) {
            return check.allowed();
        }
        return super.hasPermission(permission);
    }

    @Override
    public java.util.Set<PermissionAttachmentInfo> getEffectivePermissions() {
        return super.getEffectivePermissions();
    }
}
