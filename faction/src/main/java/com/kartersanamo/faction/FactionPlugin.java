package com.kartersanamo.faction;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.BukkitCommandManager;
import com.kartersanamo.faction.commands.FactionCoreCommand;
import com.kartersanamo.faction.commands.faction.admin.*;
import com.kartersanamo.faction.commands.faction.claim.*;
import com.kartersanamo.faction.commands.faction.economy.*;
import com.kartersanamo.faction.commands.faction.info.*;
import com.kartersanamo.faction.commands.faction.membership.*;
import com.kartersanamo.faction.commands.faction.misc.BundleSubCommand;
import com.kartersanamo.faction.commands.faction.relation.AllySubCommand;
import com.kartersanamo.faction.commands.faction.relation.EnemySubCommand;
import com.kartersanamo.faction.commands.faction.relation.PeacefulSubCommand;
import com.kartersanamo.faction.commands.faction.relation.TruceSubCommand;
import com.kartersanamo.faction.commands.faction.role.*;
import com.kartersanamo.faction.commands.faction.teleport.*;
import com.kartersanamo.faction.listener.ClaimProtectionListener;
import com.kartersanamo.faction.listener.FactionCoreListener;
import com.kartersanamo.faction.listener.FactionListener;
import com.kartersanamo.faction.listener.ShieldListener;
import com.kartersanamo.faction.systems.FactionSystem;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;

public class FactionPlugin extends JavaPlugin {
    private static FactionPlugin plugin;
    private FactionSystem factionSystem;

    public static FactionPlugin getInstance() {
        return plugin;
    }

    public FactionSystem getFactionSystem() {
        return factionSystem;
    }

    private static List<BaseCommand> createCommands(FactionSystem factionSystem) {
        return Arrays.asList(
                new CreateFactionSubCommand(factionSystem),
                new LeaveSubCommand(factionSystem),
                new DisbandSubCommand(factionSystem),
                new InviteSubCommand(factionSystem),
                new AltSubCommand(factionSystem),
                new JoinSubCommand(factionSystem),
                new OpenSubCommand(factionSystem),
                new RosterSubCommand(factionSystem),
                new ReserveSubCommand(factionSystem),
                new ShowInvitesSubCommand(factionSystem),
                new DeleteInviteSubCommand(factionSystem),
                new KickSubCommand(factionSystem),
                new BanSubCommand(factionSystem),
                new UnbanSubCommand(factionSystem),
                new PromoteSubCommand(factionSystem),
                new ColeaderSubCommand(factionSystem),
                new ModSubCommand(factionSystem),
                new OwnerSubCommand(factionSystem),
                new OwnerListSubCommand(factionSystem),
                new DefaultRankSubCommand(factionSystem),
                new TitleSubCommand(factionSystem),
                new PermissionsSubCommand(factionSystem),
                new AllySubCommand(factionSystem),
                new EnemySubCommand(factionSystem),
                new TruceSubCommand(factionSystem),
                new PeacefulSubCommand(factionSystem),
                new ClaimSubCommand(factionSystem),
                new UnclaimSubCommand(factionSystem),
                new UnclaimAllSubCommand(factionSystem),
                new AutoClaimSubCommand(factionSystem),
                new MapSubCommand(factionSystem),
                new ShowClaimsSubCommand(factionSystem),
                new SeeChunkSubCommand(factionSystem),
                new SetBaseClaimSubCommand(factionSystem),
                new ShieldSubCommand(factionSystem),
                new SetCoreSubCommand(factionSystem),
                new CornerSubCommand(factionSystem),
                new SafeUnclaimAllSubCommand(factionSystem),
                new WarzoneUnclaimAllSubCommand(factionSystem),
                new SetHomeSubCommand(factionSystem),
                new HomeSubCommand(factionSystem),
                new DeleteHomeSubCommand(factionSystem),
                new SetWarpSubCommand(factionSystem),
                new WarpSubCommand(factionSystem),
                new StuckSubCommand(factionSystem),
                new WildSubCommand(factionSystem),
                new FlySubCommand(factionSystem),
                new NearSubCommand(factionSystem),
                new CoordsSubCommand(factionSystem),
                new MoneySubCommand(factionSystem),
                new PowerSubCommand(factionSystem),
                new PowerboostSubCommand(factionSystem),
                new PointsSubCommand(factionSystem),
                new TNTSubCommand(factionSystem),
                new TNTFillSubCommand(factionSystem),
                new VaultSubCommand(factionSystem),
                new ChestSubCommand(factionSystem),
                new ViewChestSubCommand(factionSystem),
                new BoostersSubCommand(factionSystem),
                new GiveBoosterSubCommand(factionSystem),
                new UpgradesSubCommand(factionSystem),
                new SetMaxVaultsSubCommand(factionSystem),
                new ShowSubCommand(factionSystem),
                new HelpSubCommand(factionSystem),
                new ListSubCommand(factionSystem),
                new TopSubCommand(factionSystem),
                new DescriptionSubCommand(factionSystem),
                new TagSubCommand(factionSystem),
                new RulesSubCommand(factionSystem),
                new AnnounceSubCommand(factionSystem),
                new ChatSubCommand(factionSystem),
                new ScoreboardSubCommand(factionSystem),
                new LoginsSubCommand(factionSystem),
                new LogsSubCommand(factionSystem),
                new StatusSubCommand(factionSystem),
                new VersionSubCommand(factionSystem),
                new SaveAllSubCommand(factionSystem),
                new ReloadSubCommand(factionSystem),
                new BypassSubCommand(factionSystem),
                new ChatSpySubCommand(factionSystem),
                new ConfigSubCommand(factionSystem),
                new DebugSubCommand(factionSystem),
                new GraceSubCommand(factionSystem),
                new PermanentSubCommand(factionSystem),
                new StrikesSubCommand(factionSystem),
                new BundleSubCommand(factionSystem),
                new FactionCoreCommand(factionSystem)
        );
    }

    @Override
    public void onEnable() {
        plugin = this;
        if (!getServer().getPluginManager().isPluginEnabled("Database")) {
            getLogger().severe("Database is not enabled. Disabling Faction.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        FactionSystem system = new FactionSystem(this);
        if (!system.setupStorage()) {
            getLogger().severe("Could not create the faction database. Disabling Faction.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        factionSystem = system;
        factionSystem.load();

        BukkitCommandManager manager = new BukkitCommandManager(this);
        for (BaseCommand command : createCommands(factionSystem)) {
            manager.registerCommand(command);
        }

        getServer().getPluginManager().registerEvents(new ClaimProtectionListener(factionSystem), this);
        getServer().getPluginManager().registerEvents(new FactionListener(factionSystem), this);
        getServer().getPluginManager().registerEvents(new FactionCoreListener(factionSystem), this);
        getServer().getPluginManager().registerEvents(new ShieldListener(factionSystem), this);
        getLogger().info("Faction plugin has been enabled!");
    }

    @Override
    public void onDisable() {
        if (factionSystem != null) {
            factionSystem.shutdown();
        }
        plugin = null;
        getLogger().info("Faction plugin has been disabled!");
    }
}
