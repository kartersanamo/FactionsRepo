package com.kartersanamo.faction.messages;

import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionPlayer;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.*;

/**
 * Hardcoded player-facing faction messages.
 * Placeholders use {@code %name%} syntax. {@code %prefix%} is always available.
 */
public class Messages {
    private static final Map<String, String> STRINGS = new HashMap<>();
    private static final Map<String, List<String>> LISTS = new HashMap<>();

    static {
        STRINGS.put("prefix", "&a&lFactions &2»&r ");
        STRINGS.put("general.not-in-faction", "%prefix%&cYou are not a member of any faction.");
        STRINGS.put("general.faction-not-found", "%prefix%&cFaction not found.");
        STRINGS.put("general.player-not-found", "%prefix%&cPlayer not found.");
        STRINGS.put("general.no-permission", "%prefix%&cYou don't have permission to do that.");
        STRINGS.put("general.player-only", "%prefix%&cOnly players can use this command.");
        STRINGS.put("general.already-in-faction", "%prefix%&cYou are already in a faction.");
        STRINGS.put("general.not-leader", "%prefix%&cYou must be the faction leader.");
        STRINGS.put("general.could-not", "%prefix%&cCould not complete that action.");
        STRINGS.put("general.wilderness", "Wilderness");
        STRINGS.put("create.success", "%prefix%&7You created the faction &e%faction%&7!");
        STRINGS.put("create.exists", "%prefix%&cThat tag is already in use.");
        STRINGS.put("create.invalid-name", "%prefix%&cThat tag is invalid. Use 3-16 letters or numbers.");
        STRINGS.put("leave.success", "%prefix%&7You left &e%faction%&7.");
        STRINGS.put("leave.leader", "%prefix%&cLeaders must use &e/f disband&c or transfer ownership first.");
        STRINGS.put("leave.failed", "%prefix%&cCould not leave the faction.");
        STRINGS.put("disband.success", "%prefix%&7You disbanded &e%faction%&7.");
        STRINGS.put("disband.not-leader", "%prefix%&cOnly the faction leader can disband.");
        STRINGS.put("disband.failed", "%prefix%&cCould not disband the faction.");
        STRINGS.put("disband.permanent", "%prefix%&cThat faction is permanent and cannot be disbanded.");
        STRINGS.put("invite.success", "%prefix%&7Invited &e%player% &7to &e%faction%&7.");
        STRINGS.put("invite.notified", "%prefix%&7You were invited to &e%faction%&7. Type &e/f join %faction%");
        STRINGS.put("invite.not-leader", "%prefix%&cYou cannot invite players.");
        STRINGS.put("invite.self", "%prefix%&cYou cannot invite yourself.");
        STRINGS.put("invite.already-member", "%prefix%&cThat player is already in a faction.");
        STRINGS.put("invite.failed", "%prefix%&cCould not invite that player.");
        STRINGS.put("alt.success", "%prefix%&7Invited &e%player% &7as an alt to &e%faction%&7.");
        STRINGS.put("alt.notified", "%prefix%&7You were invited as an alt to &e%faction%&7. Type &e/f join %faction%");
        STRINGS.put("alt.not-leader", "%prefix%&cYou cannot invite alts.");
        STRINGS.put("alt.self", "%prefix%&cYou cannot invite yourself as an alt.");
        STRINGS.put("alt.already-member", "%prefix%&cThat player is already in a faction.");
        STRINGS.put("alt.failed", "%prefix%&cCould not invite that player as an alt.");
        STRINGS.put("join.success", "%prefix%&7You joined &e%faction%&7!");
        STRINGS.put("join.no-invite", "%prefix%&cYou do not have an invite to that faction.");
        STRINGS.put("join.banned", "%prefix%&cYou are banned from that faction.");
        STRINGS.put("join.failed", "%prefix%&cCould not join that faction.");
        STRINGS.put("kick.success", "%prefix%&7You kicked &e%player% &7from the faction.");
        STRINGS.put("kick.notified", "%prefix%&cYou were kicked from &e%faction%&c.");
        STRINGS.put("kick.not-leader", "%prefix%&cYou cannot kick players.");
        STRINGS.put("kick.self", "%prefix%&cYou cannot kick yourself.");
        STRINGS.put("kick.not-member", "%prefix%&cThat player is not in your faction.");
        STRINGS.put("kick.is-leader", "%prefix%&cYou cannot kick the faction leader.");
        STRINGS.put("kick.failed", "%prefix%&cCould not kick that player.");
        STRINGS.put("ban.success", "%prefix%&7Banned &e%player% &7from the faction.");
        STRINGS.put("ban.failed", "%prefix%&cCould not ban that player.");
        STRINGS.put("unban.success", "%prefix%&7Unbanned &e%player% &7from the faction.");
        STRINGS.put("unban.failed", "%prefix%&cCould not unban that player.");
        STRINGS.put("open.now-open", "%prefix%&7Your faction is now &aopen&7.");
        STRINGS.put("open.now-closed", "%prefix%&7Your faction is now &cclosed&7.");
        STRINGS.put("open.not-leader", "%prefix%&cOnly the leader can toggle open.");
        STRINGS.put("roster.header", "%prefix%&6Roster for &e%faction%&6:");
        STRINGS.put("roster.line", "&7- &f%player%%title% &8(&e%role%&8, &7%status%&8)");
        STRINGS.put("roster.title-format", " &8[&f%title%&8]");
        STRINGS.put("roster.online", "online");
        STRINGS.put("roster.offline", "offline");
        STRINGS.put("reserve.success", "%prefix%&7Reserved faction tag &e%faction%&7.");
        STRINGS.put("reserve.taken", "%prefix%&cThat tag is already taken or reserved.");
        STRINGS.put("reserve.invalid", "%prefix%&cInvalid name.");
        STRINGS.put("invites.none", "%prefix%&7You have no pending invites.");
        STRINGS.put("invites.list", "%prefix%&7Invites: &e%list%");
        STRINGS.put("invites.deleted", "%prefix%&7Deleted invite from &e%faction%&7.");
        STRINGS.put("invites.missing", "%prefix%&cNo invite from that faction.");
        STRINGS.put("promote.success", "%prefix%&7Promoted &e%player%&7.");
        STRINGS.put("promote.failed", "%prefix%&cCould not promote that player.");
        STRINGS.put("coleader.success", "%prefix%&e%player% &7is now a coleader.");
        STRINGS.put("coleader.failed", "%prefix%&cCould not set coleader.");
        STRINGS.put("mod.success", "%prefix%&e%player% &7is now a mod.");
        STRINGS.put("mod.failed", "%prefix%&cCould not set mod.");
        STRINGS.put("owner.success", "%prefix%&7Leadership transferred to &e%player%&7.");
        STRINGS.put("owner.failed", "%prefix%&cCould not transfer leadership.");
        STRINGS.put("ownerlist.header", "%prefix%&6Leadership for &e%faction%&6:");
        STRINGS.put("ownerlist.line", "&7- &f%player% &8(&e%role%&8)");
        STRINGS.put("defaultrank.success", "%prefix%&7Default rank set to &e%rank%&7.");
        STRINGS.put("defaultrank.invalid", "%prefix%&cInvalid rank. Use RECRUIT, MEMBER, MOD, or COLEADER.");
        STRINGS.put("defaultrank.cannot-leader", "%prefix%&cDefault rank cannot be LEADER.");
        STRINGS.put("defaultrank.not-leader", "%prefix%&cOnly the leader can set default rank.");
        STRINGS.put("title.success", "%prefix%&7Set title for &e%player% &7to &f%title%&7.");
        STRINGS.put("title.failed", "%prefix%&cCould not set title.");
        STRINGS.put("perms.header", "%prefix%&6Role permissions:");
        STRINGS.put("perms.leader", "&eLEADER&7: all");
        STRINGS.put("perms.coleader", "&eCOLEADER&7: invite, kick, claim, home");
        STRINGS.put("perms.mod", "&eMOD&7: invite, claim");
        STRINGS.put("perms.member", "&eMEMBER&7: basic");
        STRINGS.put("relation.set", "%prefix%&7Set relation &e%relation% &7with &e%faction%&7.");
        STRINGS.put("relation.failed", "%prefix%&cCould not set relation.");
        STRINGS.put("relation.peaceful-on", "%prefix%&7Peaceful mode: &atrue");
        STRINGS.put("relation.peaceful-off", "%prefix%&7Peaceful mode: &cfalse");
        STRINGS.put("relation.peaceful-denied", "%prefix%&cOnly the leader can toggle peaceful.");
        STRINGS.put("claim.success", "%prefix%&7Claimed land at &e%chunk%x&7, &e%chunkz%&7.");
        STRINGS.put("claim.radius-zero", "%prefix%&cClaim radius must be greater than zero.");
        STRINGS.put("claim.already", "%prefix%&cThis land is already claimed by &e%faction%&c.");
        STRINGS.put("claim.failed", "%prefix%&cCould not claim this land.");
        STRINGS.put("claim.unclaim-radius-zero", "%prefix%&cUnclaim radius must be greater than zero.");
        STRINGS.put("claim.unclaim-success", "%prefix%&7Unclaimed land at &e%chunk%x&7, &e%chunkz%&7.");
        STRINGS.put("claim.unclaim-none", "%prefix%&cThis land is not claimed.");
        STRINGS.put("claim.unclaim-other", "%prefix%&cThis land belongs to &e%faction%&c.");
        STRINGS.put("claim.unclaim-failed", "%prefix%&cCould not unclaim this land.");
        STRINGS.put("claim.unclaim-all", "%prefix%&7Unclaimed all faction land.");
        STRINGS.put("claim.unclaim-all-failed", "%prefix%&cCould not unclaim all land.");
        STRINGS.put("claim.unclaim-core", "%prefix%&cYou cannot unclaim a chunk with a Faction Core in it.");
        STRINGS.put("claim.unclaim-all-core", "%prefix%&cYou cannot unclaim all land while a Faction Core is placed. Pick it up first.");
        STRINGS.put("claim.autoclaim-on", "%prefix%&7Autoclaim &aenabled&7.");
        STRINGS.put("claim.autoclaim-off", "%prefix%&7Autoclaim &cdisabled&7.");
        STRINGS.put("claim.show-header", "%prefix%&6Claims for &e%faction% &7(%amount%):");
        STRINGS.put("claim.show-none", "%prefix%&7No claims.");
        STRINGS.put("claim.show-line", "&7- &f%world% &e%chunk%x&7, &e%chunkz%");
        STRINGS.put("claim.show-more", "&8...and more");
        STRINGS.put("claim.seechunk", "%prefix%&7SeeChunk &e%state%&7. Chunk &e%chunk%x&7, &e%chunkz% &8(&7%owner%&8)");
        STRINGS.put("claim.base-set", "%prefix%&7Base claim set to &e%chunk%x&7, &e%chunkz%&7.");
        STRINGS.put("claim.base-failed", "%prefix%&cCould not set base claim. Stand in your claimed land.");
        STRINGS.put("claim.corner", "%prefix%&7Teleported to corner &e%index%&7/&e4&7.");
        STRINGS.put("claim.corner-failed", "%prefix%&cCould not find corner.");
        STRINGS.put("claim.safe-unclaim", "%prefix%&7Unclaimed all Safezone land.");
        STRINGS.put("claim.safe-missing", "%prefix%&cSafezone faction not found.");
        STRINGS.put("claim.warzone-unclaim", "%prefix%&7Unclaimed all Warzone land.");
        STRINGS.put("claim.warzone-missing", "%prefix%&cWarzone faction not found.");
        STRINGS.put("claim.protected", "%prefix%&cYou cannot build here.");
        STRINGS.put("map.header", "&8&l&m--------------&r&8&l<&r &2(%x%,%z%)&r %color%%faction%&r &8&l>&m--------------");
        STRINGS.put("map.wilderness", "&2Wilderness");
        STRINGS.put("map.legend-entry", "%color%%symbol%&7: %faction% ");
        STRINGS.put("home.set", "%prefix%&7Faction home set.");
        STRINGS.put("home.set-failed", "%prefix%&cCould not set home.");
        STRINGS.put("home.not-your-claim", "%prefix%&cYou can only set the faction home in your own claims.");
        STRINGS.put("home.teleport", "%prefix%&7Teleported home.");
        STRINGS.put("home.teleport-failed", "%prefix%&cNo faction home set.");
        STRINGS.put("home.deleted", "%prefix%&7Faction home deleted.");
        STRINGS.put("home.delete-failed", "%prefix%&cCould not delete home.");
        STRINGS.put("warp.set", "%prefix%&7Warp &e%warp% &7set.");
        STRINGS.put("warp.set-failed", "%prefix%&cCould not set warp.");
        STRINGS.put("warp.list", "%prefix%&7Warps: &e%list%");
        STRINGS.put("warp.none", "%prefix%&7No warps. Usage: &e/f warp <name>");
        STRINGS.put("warp.teleport", "%prefix%&7Warped to &e%warp%&7.");
        STRINGS.put("warp.missing", "%prefix%&cWarp not found.");
        STRINGS.put("teleport.stuck", "%prefix%&7Teleported out of claimed land.");
        STRINGS.put("teleport.stuck-failed", "%prefix%&cCould not find a safe spot.");
        STRINGS.put("teleport.wild", "%prefix%&7Teleported to wilderness.");
        STRINGS.put("teleport.wild-failed", "%prefix%&cCould not find wilderness.");
        STRINGS.put("teleport.fly-on", "%prefix%&7Faction fly &aenabled&7.");
        STRINGS.put("teleport.fly-off", "%prefix%&7Faction fly &cdisabled&7.");
        STRINGS.put("teleport.fly-denied", "%prefix%&cYou can only fly in your own claims.");
        STRINGS.put("teleport.coords-shared", "%prefix%&7Shared coords with your faction.");
        STRINGS.put("teleport.coords-broadcast", "%prefix%&e%player% &7coords: &f%x%&7, &f%y%&7, &f%z% &8(&7%world%&8)");
        STRINGS.put("teleport.near-header", "%prefix%&6Nearby players:");
        STRINGS.put("teleport.near-none", "%prefix%&7No players nearby.");
        STRINGS.put("teleport.near-line", "&7- &f%player% &8[&e%faction%&8]%mark% &7%distance%m");
        STRINGS.put("teleport.near-member", " &a(member)");
        STRINGS.put("teleport.near-enemy", " &c(enemy)");
        STRINGS.put("teleport.near-ally", " &d(ally)");
        STRINGS.put("money.balance", "%prefix%&7Faction balance: &e$%amount%");
        STRINGS.put("money.deposited", "%prefix%&7Deposited &e$%amount%&7.");
        STRINGS.put("money.withdrew", "%prefix%&7Withdrew &e$%amount%&7.");
        STRINGS.put("money.deposit-failed", "%prefix%&cDeposit failed.");
        STRINGS.put("money.withdraw-failed", "%prefix%&cWithdraw failed.");
        STRINGS.put("money.usage", "%prefix%&cUsage: &e/f money [deposit|withdraw] [amount]");
        STRINGS.put("power.info", "%prefix%&e%faction% &7power: &f%power%&7/&f%max% &8(boost &a+%boost%&8, land &e%land%&8)");
        STRINGS.put("power.boost-set", "%prefix%&7Set power boost for &e%faction% &7to &e%boost%&7.");
        STRINGS.put("points.info", "%prefix%&e%faction% &7points: &f%points%");
        STRINGS.put("points.set", "%prefix%&7Set points for &e%faction% &7to &e%points%&7.");
        STRINGS.put("points.earned", "%prefix%&7Your faction earned &b%points% &7points from &e%reason%&7.");
        STRINGS.put("points.missing-core", "%prefix%&cYour faction needs a placed Faction Core to earn points. Use &e/f setcore&c.");
        STRINGS.put("core.given", "%prefix%&7Place this &bFaction Core &7in your base claim.");
        STRINGS.put("core.given-place", "%prefix%&7If it is not placed, your faction cannot gain points. Right-click air to cancel.");
        STRINGS.put("core.placed", "%prefix%&aFaction Core placed. Your faction can now earn points.");
        STRINGS.put("core.cancelled", "%prefix%&cYou cancelled Faction Core placement.");
        STRINGS.put("core.already-placed", "%prefix%&cYour faction already has a core placed.");
        STRINGS.put("core.not-placed", "%prefix%&cYour faction does not have a core placed. Use &e/f setcore&c.");
        STRINGS.put("core.target-not-placed", "%prefix%&cThat faction does not have a core placed.");
        STRINGS.put("core.need-base", "%prefix%&cSet a base claim with &e/f setbase &cbefore placing a core.");
        STRINGS.put("core.need-base-place", "%prefix%&cYou can only place the Faction Core in your base claim.");
        STRINGS.put("core.leader-only", "%prefix%&cOnly the faction leader can do this.");
        STRINGS.put("core.picked-up", "%prefix%&7Faction Core picked up. Your points have been reset to 0.");
        STRINGS.put("core.cannot-break", "%prefix%&cYou cannot break a Faction Core. Use the core menu to pick it up.");
        STRINGS.put("core.need-own", "%prefix%&cYour faction must have a core placed to raid another core.");
        STRINGS.put("core.peaceful", "%prefix%&cPeaceful factions cannot raid or be raided.");
        STRINGS.put("core.shielded", "%prefix%&cThat faction is shielded and cannot be raided.");
        STRINGS.put("shield.status", "%prefix%&7Shield: %status% &8- &f%window% &7(%hours%h windows).");
        STRINGS.put("shield.waiting", "%prefix%&7The shield will first be able to activate in &e%remaining%&7.");
        STRINGS.put("shield.set", "%prefix%&7Shield time set to &e%window%&7. It will not activate for the first time for &e%delay% hours&7 (&e%remaining%&7 remaining).");
        STRINGS.put("shield.invalid-time", "%prefix%&cUse a start time like &e7am&c, &e7pm&c, or &e19&c.");
        STRINGS.put("shield.need-base", "%prefix%&cSet a base claim with &e/f setbase &cbefore the shield can protect explosions.");
        STRINGS.put("shield.activated", "%prefix%&aYour faction shield is now active &7(%window%&7). Explosions are disabled in your base claims.");
        STRINGS.put("core.friendly", "%prefix%&cYou cannot raid an ally or truce.");
        STRINGS.put("core.cooldown", "%prefix%&cThat core was raided recently. Try again in &e%time%&c.");
        STRINGS.put("core.raid-blank", " ");
        STRINGS.put("core.raid-title", "&4&lFACTION RAIDED");
        STRINGS.put("core.raid-line", "&b%raider% &fhas raided &c%target%&f!");
        STRINGS.put("core.raid-stolen", "&bPoints &fstolen: &e%points%");
        STRINGS.put("core.admin-not-placed", "%prefix%&c%faction% does not have a core placed.");
        STRINGS.put("core.admin-world-missing", "%prefix%&cCould not resolve %faction%'s core world.");
        STRINGS.put("core.admin-view", "%prefix%&e%faction%&7's core: &a%world% &f%x%&7, &f%y%&7, &f%z%");
        STRINGS.put("core.admin-regen", "%prefix%&7Restored &e%faction%&7's core at &a%world% &f%x%&7, &f%y%&7, &f%z%&7.");
        STRINGS.put("tnt.balance", "%prefix%&7Faction TNT bank: &e%amount%");
        STRINGS.put("tnt.added", "%prefix%&7Added &e%amount% &7TNT. Bank: &e%total%");
        STRINGS.put("tnt.took", "%prefix%&7Took &e%amount% &7TNT. Bank: &e%total%");
        STRINGS.put("tnt.not-enough", "%prefix%&cNot enough TNT in the bank.");
        STRINGS.put("tnt.usage", "%prefix%&cUsage: &e/f tnt [add|take] [amount]");
        STRINGS.put("tnt.fill-success", "%prefix%&7Filled dispenser with &e%amount% &7TNT.");
        STRINGS.put("tnt.fill-look", "%prefix%&cLook at a dispenser.");
        STRINGS.put("tnt.fill-invalid", "%prefix%&cAmount must be positive.");
        STRINGS.put("vault.opened", "%prefix%&7Opened temporary vault &e#%number% &7(not persisted yet).");
        STRINGS.put("vault.invalid", "%prefix%&cVault must be between &e1 &cand &e%max%&c.");
        STRINGS.put("vault.chest-opened", "%prefix%&7Opened temporary faction chest &7(not persisted yet).");
        STRINGS.put("vault.view-opened", "%prefix%&7Opened view of &e%faction% &7chest &7(empty placeholder).");
        STRINGS.put("vault.max-set", "%prefix%&7Max vaults for &e%faction% &7set to &e%max%&7.");
        STRINGS.put("boosters.none", "%prefix%&7No active boosters.");
        STRINGS.put("boosters.given", "%prefix%&7Granted booster '&e%booster%&7' to &e%faction% &7(placeholder).");
        STRINGS.put("upgrades.header", "%prefix%&6Upgrades for &e%faction%&6:");
        STRINGS.put("upgrades.vaults", "&7- Max vaults: &e%max%");
        STRINGS.put("upgrades.powerboost", "&7- Power boost: &a+%boost%");
        STRINGS.put("territory.change", "%prefix% &fLeaving %from_faction%&f, Entering %to_faction%&f.");
        STRINGS.put("list.header", "%prefix%&6Factions:");
        STRINGS.put("list.line", "&e%index%. &f%faction% &7- land &e%land%&7, members &e%members%%open%");
        STRINGS.put("list.open-tag", " &a[open]");
        STRINGS.put("list.none", "%prefix%&7No factions.");
        STRINGS.put("top.header", "%prefix%&6Top factions by &e%type%&6:");
        STRINGS.put("top.line", "&e%index%. &f%faction% &7- &e%value%");
        STRINGS.put("help-footer", "&7Type &e/f help %next% &7for more. &8| &7Page &e%page%&7/&e%total%");
        STRINGS.put("help-end", "&8&l&m-------------------------------------");
        STRINGS.put("description.success", "%prefix%&7Description updated.");
        STRINGS.put("description.failed", "%prefix%&cCould not set description.");
        STRINGS.put("tag.success", "%prefix%&7Faction renamed to &e%faction%&7.");
        STRINGS.put("tag.failed", "%prefix%&cCould not rename faction.");
        STRINGS.put("rules.none", "%prefix%&7No rules set.");
        STRINGS.put("rules.view", "%prefix%&7Rules: &7%rules%");
        STRINGS.put("rules.success", "%prefix%&7Rules updated.");
        STRINGS.put("rules.failed", "%prefix%&cCould not set rules.");
        STRINGS.put("announce.format", "%prefix%&6[Announcement] &e%player%&7: &f%message%");
        STRINGS.put("chat.mode", "%prefix%&7Chat mode: &e%mode%");
        STRINGS.put("chat.format-faction", "&a%rank%%player%:&r %message%");
        STRINGS.put("chat.format-ally", "&d%rank%%faction% %player%:&r %message%");
        STRINGS.put("chat.format-truce", "&b%rank%%faction% %player%:&r %message%");
        STRINGS.put("chat.spy", "&8[&cChatSpy&8] &7%player%&8: &f%message%");
        STRINGS.put("scoreboard.on", "%prefix%&7Faction scoreboard &aenabled&7 &7(sidebar coming later).");
        STRINGS.put("scoreboard.off", "%prefix%&7Faction scoreboard &cdisabled&7 &7(sidebar coming later).");
        STRINGS.put("logins.header", "%prefix%&6Online members:");
        STRINGS.put("logins.line", "&7- &f%player%");
        STRINGS.put("logs.none", "%prefix%&7Faction logs are not stored yet.");
        STRINGS.put("status.you", "%prefix%&7You: &e%faction%");
        STRINGS.put("status.chunk", "%prefix%&7Chunk &e%chunk%x&7, &e%chunkz%&7: &e%owner%");
        STRINGS.put("status.chat", "%prefix%&7Chat: &e%mode%");
        STRINGS.put("status.autoclaim", "%prefix%&7Autoclaim: &e%state%");
        STRINGS.put("status.fly", "%prefix%&7Fly: &e%state%");
        STRINGS.put("admin.saved", "%prefix%&7Factions saved.");
        STRINGS.put("admin.reloaded", "%prefix%&7Factions and config reloaded from disk.");
        STRINGS.put("admin.bypass-on", "%prefix%&7You have &aenabled &7admin bypass mode.");
        STRINGS.put("admin.bypass-off", "%prefix%&7You have &cdisabled &7admin bypass mode.");
        STRINGS.put("admin.chatspy-on", "%prefix%&7Chat spy &aenabled&7.");
        STRINGS.put("admin.chatspy-off", "%prefix%&7Chat spy &cdisabled&7.");
        STRINGS.put("admin.config", "%prefix%&7Edit &eplugins/Faction/config.yml&7, then use &e/f reload&7. Faction data lives in the database.");
        STRINGS.put("admin.debug-factions", "%prefix%&7Factions: &e%amount%");
        STRINGS.put("admin.debug-yours", "%prefix%&7Your faction: &e%faction%");
        STRINGS.put("admin.debug-bypass", "%prefix%&7Bypass: &e%state%");
        STRINGS.put("admin.debug-autoclaim", "%prefix%&7Autoclaim: &e%state%");
        STRINGS.put("admin.grace", "%prefix%&7Grace for &e%faction%&7: &e%state%");
        STRINGS.put("admin.permanent", "%prefix%&7Permanent for &e%faction%&7: &e%state%");
        STRINGS.put("admin.strikes-view", "%prefix%&e%faction% &7strikes: &f%strikes%");
        STRINGS.put("admin.strikes-set", "%prefix%&7Set strikes for &e%faction% &7to &e%strikes%&7.");
        STRINGS.put("admin.version", "%prefix%&7%version%");
        STRINGS.put("misc.bundle", "%prefix%&7Faction bundles are not configured yet.");
        STRINGS.put("fly.disabled-territory", "%prefix%&cFaction fly disabled &7(left your territory).");
        LISTS.put("show", List.of("&8&l&m----------------&r&8<&r&a%faction%&r&8>&m&l----------------", "&2* &aOwner: &f%owner%", "&2* &aDescription: &f%description%", "&2* &aLand / Power / Max Power: &f%land% &8/ &f%power% &8/ &f%maxpower%", "&2* &aShield Status: %shield_status% &8- &f%shield_time%", "&2* &aFounded: &f%founded%", "&2* &aAllies: %allies%", "&2* &aTruces: %truces%", "&2* &aEnemies: %enemies%", "&2* &aPoints: &f%points%", "&2* &aCore: %core%", "&2* &aValue: &f%value%", "&2* &aOnline Members: &8[&f%online%/%total%&8] %online_list%", "&2* &aOffline Members: &8[&f%offline%/%total%&8] %offline_list%", "&2* &aAlts: &f%alts%", "&8&l&m-------------------------------------"));
        LISTS.put("help-1", List.of("&8&l&m----------------&r&8<&r&aFaction Help &7(%page%/%total%)&r&8>&m&l----------------", "&2* &a/f create <tag> &7- Create a faction.", "&2* &a/f join <faction> &7- Join an open or invited faction.", "&2* &a/f leave &7- Leave your faction.", "&2* &a/f disband &7- Disband your faction.", "&2* &a/f invite <player> &7- Invite a player.", "&2* &a/f alt <player> &7- Invite a player as an alt.", "&2* &a/f invites &7- List your pending invites.", "&2* &a/f deinvite <faction> &7- Delete an invite.", "&2* &a/f open &7- Toggle open joining.", "&2* &a/f roster [faction] &7- View the faction roster.", "&2* &a/f reserve <tag> &7- Reserve a faction tag.", "&2* &a/f kick <player> &7- Kick a member.", "&2* &a/f ban <player> &7- Ban a player from the faction.", "&2* &a/f unban <player> &7- Unban a player.", "&2* &a/f promote <player> &7- Promote a member."));
        LISTS.put("help-2", List.of("&8&l&m----------------&r&8<&r&aFaction Help &7(%page%/%total%)&r&8>&m&l----------------", "&2* &a/f coleader <player> &7- Set a member as coleader.", "&2* &a/f mod <player> &7- Set a member as mod.", "&2* &a/f owner <player> &7- Transfer leadership.", "&2* &a/f ownerlist &7- Show faction leadership.", "&2* &a/f defaultrank <rank> &7- Set the join default rank.", "&2* &a/f title <player> <title> &7- Set a member title.", "&2* &a/f perms &7- View role permissions.", "&2* &a/f ally <faction> &7- Ally another faction.", "&2* &a/f enemy <faction> &7- Enemy another faction.", "&2* &a/f truce <faction> &7- Truce with another faction.", "&2* &a/f peaceful &7- Toggle peaceful mode.", "&2* &a/f claim [radius] &7- Claim land for your faction.", "&2* &a/f unclaim [radius] &7- Unclaim land for your faction.", "&2* &a/f unclaimall &7- Unclaim all of your land.", "&2* &a/f autoclaim &7- Toggle autoclaim."));
        LISTS.put("help-3", List.of("&8&l&m----------------&r&8<&r&aFaction Help &7(%page%/%total%)&r&8>&m&l----------------", "&2* &a/f map &7- Show a map of nearby claims.", "&2* &a/f showclaims [faction] &7- List faction claims.", "&2* &a/f seechunk &7- Toggle see-chunk outlines.", "&2* &a/f setbase &7- Set your base claim.", "&2* &a/f shield [time] &7- View or set your faction shield window.", "&2* &a/f corner &7- Teleport to a map corner.", "&2* &a/f sethome &7- Set the faction home.", "&2* &a/f home &7- Teleport to the faction home.", "&2* &a/f delhome &7- Delete the faction home.", "&2* &a/f setwarp <name> &7- Set a faction warp.", "&2* &a/f warp [name] &7- Warp or list warps.", "&2* &a/f stuck &7- Teleport out of claimed land.", "&2* &a/f wild &7- Teleport to wilderness.", "&2* &a/f fly &7- Toggle fly in your claims.", "&2* &a/f near &7- Show nearby players.", "&2* &a/f coords &7- Share your coords with the faction."));
        LISTS.put("help-4", List.of("&8&l&m----------------&r&8<&r&aFaction Help &7(%page%/%total%)&r&8>&m&l----------------", "&2* &a/f show [faction|player] &7- Show faction info.", "&2* &a/f list &7- List all factions.", "&2* &a/f top [base|pvp|expedition|land|power] &7- Top factions. Base Points are the main /f top metric.", "&2* &a/f money [deposit|withdraw] [amt] &7- Faction bank balance or transfer.", "&2* &a/f power [faction] &7- View faction power.", "&2* &a/f points [faction] &7- View faction points and the award table. A placed core is required to earn them.", "&2* &a/f setcore &7- Place your Faction Core.", "&2* &a/f core &7- View your Faction Core. Right-click an enemy core to raid it.", "&2* &a/f tnt [add|take] [amount] &7- Faction TNT bank.", "&2* &a/f tntfill <amount> &7- Fill a dispenser from the TNT bank.", "&2* &a/f vault <number> &7- Open a faction vault.", "&2* &a/f chest &7- Open the faction chest.", "&2* &a/f viewchest <faction> &7- View another faction chest.", "&2* &a/f boosters &7- View active boosters.", "&2* &a/f upgrades &7- View faction upgrades.", "&2* &a/f desc <text> &7- Set the faction description.", "&2* &a/f tag <name> &7- Rename your faction."));
        LISTS.put("help-5", List.of("&8&l&m----------------&r&8<&r&aFaction Help &7(%page%/%total%)&r&8>&m&l----------------", "&2* &a/f rules [text] &7- View or set faction rules.", "&2* &a/f announce <message> &7- Announce to your faction.", "&2* &a/f chat [f|a|t|public] &7- Change chat mode.", "&2* &a/f scoreboard &7- Toggle the faction scoreboard.", "&2* &a/f logins &7- List online faction members.", "&2* &a/f logs &7- View faction logs.", "&2* &a/f status &7- View your status flags.", "&2* &a/f version &7- Show plugin version.", "&2* &a/f bundle &7- Faction bundles.", "&2* &a/f help [page] &7- This help menu."));
        LISTS.put("help-admin-1", List.of("&8&l&m----------------&r&8<&r&aFaction Admin Help &7(%page%/%total%)&r&8>&m&l----------------", "&2* &a/f powerboost <faction> <amt> &7- Set power boost.", "&2* &a/f setmaxvaults <faction> <n> &7- Set max vaults.", "&2* &a/f givebooster <faction> <name> &7- Give a booster.", "&2* &a/f points <faction> <amt> &7- Set faction points.", "&2* &a/f bypass &7- Toggle admin bypass.", "&2* &a/f chatspy &7- Toggle chat spy.", "&2* &a/f saveall &7- Save all faction data.", "&2* &a/f reload &7- Reload factions and config from disk.", "&2* &a/f grace <faction> &7- Toggle grace/shield.", "&2* &a/f permanent <faction> &7- Toggle permanent.", "&2* &a/f strikes <faction> [amt] &7- View or set strikes.", "&2* &a/f safeunclaimall &7- Unclaim all Safezone.", "&2* &a/f warzoneunclaimall &7- Unclaim all Warzone.", "&2* &a/f debug &7- Show debug info.", "&2* &a/f config &7- Config help.", "&2* &a/factioncore view <faction> &7- Show a faction core location.", "&2* &a/factioncore regen <faction> &7- Restore a missing core beacon."));
    }

    @Getter
    private final String prefix;

    public Messages() {
        prefix = colorize(STRINGS.getOrDefault("prefix", "&a&lFactions &2»&r "));
    }

    public boolean hasList(String path) {
        List<String> list = LISTS.get(path);
        return list != null && !list.isEmpty();
    }

    public String raw(String path) {
        String value = STRINGS.get(path);
        if (value == null) {
            return colorize("&cMissing message: " + path);
        }
        return value;
    }

    public List<String> rawList(String path) {
        List<String> list = LISTS.get(path);
        if (list == null || list.isEmpty()) {
            String single = STRINGS.get(path);
            if (single != null) {
                return Collections.singletonList(single);
            }
            return Collections.singletonList("&cMissing message: " + path);
        }
        return list;
    }

    public String format(String path, Object... placeholders) {
        return apply(raw(path), placeholders);
    }

    public String formatTemplate(String template, Object... placeholders) {
        return apply(template, placeholders);
    }

    public List<String> formatList(String path, Object... placeholders) {
        List<String> formatted = new ArrayList<>();
        for (String line : rawList(path)) {
            formatted.add(apply(line, placeholders));
        }
        return formatted;
    }

    public void send(CommandSender sender, String path, Object... placeholders) {
        if (sender == null) {
            return;
        }
        if (hasList(path)) {
            for (String line : formatList(path, placeholders)) {
                sender.sendMessage(line);
            }
            return;
        }
        sender.sendMessage(format(path, placeholders));
    }

    public void sendRaw(CommandSender sender, String message) {
        if (sender == null || message == null) {
            return;
        }
        sender.sendMessage(colorize(message.replace("%prefix%", prefix)));
    }

    public void sendBlank(CommandSender sender) {
        if (sender != null) {
            sender.sendMessage("");
        }
    }

    public void broadcast(String path, Object... placeholders) {
        String message = format(path, placeholders);
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(message);
        }
        Bukkit.getConsoleSender().sendMessage(message);
    }

    public void broadcastFaction(Faction faction, String path, Object... placeholders) {
        if (faction == null) {
            return;
        }
        String message = format(path, placeholders);
        for (FactionPlayer member : faction.getMembers()) {
            Player online = member.getPlayer();
            if (online != null) {
                online.sendMessage(message);
            }
        }
    }

    public void broadcastFactionRaw(Faction faction, String message) {
        if (faction == null || message == null) {
            return;
        }
        String colored = colorize(message.replace("%prefix%", prefix));
        for (FactionPlayer member : faction.getMembers()) {
            Player online = member.getPlayer();
            if (online != null) {
                online.sendMessage(colored);
            }
        }
    }

    public static String colorize(String input) {
        if (input == null) {
            return "";
        }
        return ChatColor.translateAlternateColorCodes('&', input);
    }

    private String apply(String template, Object... placeholders) {
        Map<String, String> map = toMap(placeholders);
        String result = template.replace("%prefix%", prefix);
        for (Map.Entry<String, String> entry : map.entrySet()) {
            result = result.replace("%" + entry.getKey() + "%", entry.getValue());
        }
        return colorize(result);
    }

    private static Map<String, String> toMap(Object... placeholders) {
        Map<String, String> map = new HashMap<>();
        if (placeholders == null) {
            return map;
        }
        if (placeholders.length % 2 != 0) {
            throw new IllegalArgumentException("Placeholders must be key/value pairs");
        }
        for (int i = 0; i < placeholders.length; i += 2) {
            Object key = placeholders[i];
            Object value = placeholders[i + 1];
            map.put(String.valueOf(key), value == null ? "" : String.valueOf(value));
        }
        return map;
    }
}
