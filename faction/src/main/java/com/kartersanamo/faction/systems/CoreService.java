package com.kartersanamo.faction.systems;

import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.faction.model.*;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.concurrent.TimeUnit;

/**
 * Faction Core placement, pickup, and raids. Points can only be earned while a core is placed.
 */
public class CoreService {
    public static final double RAID_STEAL_RATIO = 0.33D;
    public static final long RAID_COOLDOWN_MILLIS = TimeUnit.HOURS.toMillis(24);
    private static final String CORE_ITEM_NAME = ColorUtil.translate("&b&lFaction Core");

    private final FactionRegistry registry;

    public CoreService(FactionRegistry registry) {
        this.registry = registry;
    }

    public ItemStack createCoreItem() {
        return new ItemBuilder(Material.BEACON)
                .name("&b&lFaction Core")
                .lore(
                        "&7This &bFaction Core &7must be placed down",
                        "&7inside of a base claim. If this is not placed,",
                        "&7then your faction will not be able to gain",
                        "&7any &bpoints&7.",
                        "&8",
                        "&7Placing this down will mark its &6location &7on /f map.",
                        "&7Picking this up will reset your &bpoints &7to 0.",
                        "&fRight click &7in the air to cancel placement."
                )
                .build();
    }

    public boolean isCoreItem(ItemStack item) {
        if (item == null || item.getType() != Material.BEACON || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta.hasDisplayName() && CORE_ITEM_NAME.equals(meta.getDisplayName());
    }

    public FactionResult giveCoreItem(Player player) {
        Faction faction = registry.getFaction(player.getUniqueId());
        if (faction == null) {
            return FactionResult.NOT_IN_FACTION;
        }
        FactionPlayer member = faction.getMember(player.getUniqueId());
        if (member == null || member.getRole() != FactionRole.LEADER) {
            return FactionResult.NOT_LEADER;
        }
        if (faction.hasCorePlaced()) {
            return FactionResult.CORE_ALREADY_PLACED;
        }
        if (faction.getBaseClaimKey() == null) {
            return FactionResult.CORE_NOT_IN_BASE;
        }
        removeCoreItems(player);
        player.getInventory().addItem(createCoreItem());
        return FactionResult.SUCCESS;
    }

    public FactionResult placeCore(Player player, Block block) {
        Faction faction = registry.getFaction(player.getUniqueId());
        if (faction == null) {
            return FactionResult.NOT_IN_FACTION;
        }
        FactionPlayer member = faction.getMember(player.getUniqueId());
        if (member == null || member.getRole() != FactionRole.LEADER) {
            return FactionResult.NOT_LEADER;
        }
        if (faction.hasCorePlaced()) {
            return FactionResult.CORE_ALREADY_PLACED;
        }
        ChunkClaim claim = ChunkClaim.from(block.getLocation());
        if (faction.getBaseClaimKey() == null || !faction.getBaseClaimKey().equals(claim.toKey())) {
            return FactionResult.CORE_NOT_IN_BASE;
        }
        if (!faction.getClaims().contains(claim.toKey())) {
            return FactionResult.NOT_YOUR_CLAIM;
        }

        block.setType(Material.BEACON);
        faction.setCoreLocation(NamedLocation.from(block.getLocation()));
        faction.setCorePlacedAt(System.currentTimeMillis());
        removeCoreItems(player);
        registry.save();
        return FactionResult.SUCCESS;
    }

    public FactionResult pickupCore(Player player, Faction faction) {
        if (faction == null) {
            return FactionResult.FACTION_NOT_FOUND;
        }
        Faction actorFaction = registry.getFaction(player.getUniqueId());
        if (actorFaction == null || !actorFaction.getId().equals(faction.getId())) {
            return FactionResult.NO_PERMISSION;
        }
        FactionPlayer member = faction.getMember(player.getUniqueId());
        if (member == null || member.getRole() != FactionRole.LEADER) {
            return FactionResult.NOT_LEADER;
        }
        if (!faction.hasCorePlaced()) {
            return FactionResult.CORE_NOT_PLACED;
        }
        removePlacedCore(faction, true);
        registry.save();
        return FactionResult.SUCCESS;
    }

    public FactionResult raidCore(Player player, Faction target) {
        if (target == null) {
            return FactionResult.FACTION_NOT_FOUND;
        }
        Faction raider = registry.getFaction(player.getUniqueId());
        if (raider == null) {
            return FactionResult.NOT_IN_FACTION;
        }
        if (raider.getId().equals(target.getId())) {
            return FactionResult.SELF;
        }
        if (!raider.hasCorePlaced()) {
            return FactionResult.CORE_NEED_OWN;
        }
        if (!target.hasCorePlaced()) {
            return FactionResult.CORE_NOT_PLACED;
        }
        if (raider.isPeaceful() || target.isPeaceful()) {
            return FactionResult.CORE_PEACEFUL;
        }
        if (target.isShielded()) {
            return FactionResult.CORE_SHIELDED;
        }
        if (raider.getAllyIds().contains(target.getId()) || raider.getTruceIds().contains(target.getId())) {
            return FactionResult.CORE_FRIENDLY;
        }
        if (target.getCoreRaidCooldown() > System.currentTimeMillis()) {
            return FactionResult.CORE_COOLDOWN;
        }

        double stolen = target.getPoints() * RAID_STEAL_RATIO;
        target.setPoints(target.getPoints() - stolen);
        raider.setPoints(raider.getPoints() + stolen);
        target.setCoreRaidCooldown(System.currentTimeMillis() + RAID_COOLDOWN_MILLIS);
        registry.save();

        String stolenText = Faction.formatPoints(stolen);
        registry.getMessages().broadcast("core.raid-blank");
        registry.getMessages().broadcast("core.raid-title");
        registry.getMessages().broadcast("core.raid-line",
                "raider", raider.getName(),
                "target", target.getName());
        registry.getMessages().broadcast("core.raid-stolen", "points", stolenText);
        registry.getMessages().broadcast("core.raid-blank");
        return FactionResult.SUCCESS;
    }

    public void removePlacedCore(Faction faction, boolean resetPoints) {
        if (faction == null || !faction.hasCorePlaced()) {
            return;
        }
        Location location = toBlockLocation(faction.getCoreLocation());
        if (location != null && location.getBlock().getType() == Material.BEACON) {
            location.getBlock().setType(Material.AIR);
        }
        faction.setCoreLocation(null);
        faction.setCorePlacedAt(0L);
        if (resetPoints) {
            faction.setPoints(0D);
        }
    }

    public void removeCoreIfClaimLost(Faction faction, ChunkClaim claim) {
        if (faction == null || claim == null || !faction.hasCorePlaced()) {
            return;
        }
        Location location = toBlockLocation(faction.getCoreLocation());
        if (location == null) {
            removePlacedCore(faction, true);
            return;
        }
        if (ChunkClaim.from(location).equals(claim)) {
            removePlacedCore(faction, true);
        }
    }

    public void removeCoreIfBaseChanged(Faction faction) {
        if (faction == null || !faction.hasCorePlaced()) {
            return;
        }
        Location location = toBlockLocation(faction.getCoreLocation());
        if (location == null || faction.getBaseClaimKey() == null
                || !faction.getBaseClaimKey().equals(ChunkClaim.from(location).toKey())) {
            removePlacedCore(faction, true);
        }
    }

    public Faction getFactionByCore(Location location) {
        if (location == null) {
            return null;
        }
        for (Faction faction : registry.getAllFactions()) {
            if (isCoreBlock(faction, location)) {
                return faction;
            }
        }
        return null;
    }

    public boolean isCoreBlock(Faction faction, Location location) {
        if (faction == null || location == null || !faction.hasCorePlaced()) {
            return false;
        }
        NamedLocation core = faction.getCoreLocation();
        return location.getWorld() != null
                && core.getWorldName().equals(location.getWorld().getName())
                && location.getBlockX() == (int) Math.floor(core.getX())
                && location.getBlockY() == (int) Math.floor(core.getY())
                && location.getBlockZ() == (int) Math.floor(core.getZ());
    }

    public boolean isCoreBlock(Location location) {
        return getFactionByCore(location) != null;
    }

    public void restoreCores() {
        for (Faction faction : registry.getAllFactions()) {
            Location location = toBlockLocation(faction.getCoreLocation());
            if (location != null) {
                location.getBlock().setType(Material.BEACON);
            }
        }
    }

    public void removeCoreItems(Player player) {
        if (player == null) {
            return;
        }
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            if (isCoreItem(contents[i])) {
                player.getInventory().setItem(i, null);
            }
        }
        if (isCoreItem(player.getItemOnCursor())) {
            player.setItemOnCursor(null);
        }
    }

    public String formatRemaining(long untilMillis) {
        long remaining = Math.max(0L, untilMillis - System.currentTimeMillis());
        long hours = TimeUnit.MILLISECONDS.toHours(remaining);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(remaining) % 60L;
        if (hours > 0L) {
            return hours + "h " + minutes + "m";
        }
        return Math.max(1L, minutes) + "m";
    }

    public Location toBlockLocation(NamedLocation named) {
        if (named == null) {
            return null;
        }
        Location location = named.toLocation();
        if (location == null) {
            return null;
        }
        return location.getBlock().getLocation();
    }
}
