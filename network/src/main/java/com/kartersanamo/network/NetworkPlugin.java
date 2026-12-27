package com.kartersanamo.network;

import com.kartersanamo.network.commands.HubCommand;
import com.kartersanamo.network.commands.RebootCommand;
import com.kartersanamo.network.listeners.MOTDListener;
import com.kartersanamo.network.listeners.RebootListener;
import com.kartersanamo.network.managers.RebootManager;
import com.kartersanamo.network.managers.ServerManager;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.logging.Level;

@Getter
public class NetworkPlugin extends Plugin {

    private Configuration config;

    @Getter
    private static NetworkPlugin instance;
    private NetworkDatabase database;
    private RebootManager rebootManager;
    private ServerManager serverManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefault("config.yml");
        reloadFiles();

        database = new NetworkDatabase(this);
        if (!database.connect()) {
            getLogger().severe("Could not connect to MySQL. Disabling Network.");
            return;
        }

        File requestDir = new File(getDataFolder(), config.getString("request-dir", "restart-requests"));
        if (!requestDir.exists() && !requestDir.mkdirs()) {
            getLogger().severe("Could not create restart request directory: " + requestDir);
        }
        File scheduleDir = new File(getDataFolder(), "schedule-requests");
        if (!scheduleDir.exists() && !scheduleDir.mkdirs()) {
            getLogger().severe("Could not create schedule request directory: " + scheduleDir);
        }

        rebootManager = new RebootManager(this);
        serverManager = new ServerManager(this);

        getProxy().getPluginManager().registerCommand(this, new RebootCommand(this, rebootManager));
        getProxy().getPluginManager().registerCommand(this, new HubCommand(serverManager));
        getProxy().getPluginManager().registerListener(this, new RebootListener(this, rebootManager, serverManager));
        getProxy().getPluginManager().registerListener(this, new MOTDListener(this, rebootManager));
        new ServerStatusService(this, rebootManager).start();
        new RealmStatusService(this).start();
        rebootManager.recoverQueues();
        rebootManager.startSchedulePolling();
        getLogger().info("Network reboot command registered.");
    }

    @Override
    public void onDisable() {
        if (rebootManager != null) {
            rebootManager.shutdown();
        }
        if (database != null) {
            database.close();
        }
    }

    public NetworkDatabase database() {
        return database;
    }

    public void reloadFiles() {
        config = loadYaml("config.yml");
    }

    public Configuration config() {
        return config;
    }

    public String message(String key, String... replacements) {
        String text = switch (key) {
            case "no-permission" -> "%prefix%You do not have permission to reboot servers.";
            case "players-only" -> "%prefix%Only a player on a backend server can use this command.";
            case "usage" -> "%prefix%Usage: &e/reboot <30s|5m|1h|cancel>";
            case "console-usage" -> "%prefix%Usage: &e/reboot <30s|5m|1h|cancel> <dev-1|dev-2>";
            case "unknown-server" -> "%prefix%You are not connected to a backend server.";
            case "server-not-allowed" -> "%prefix%Reboot is only available on &edev-1 &7and &edev-2&7.";
            case "invalid-duration" ->
                    "%prefix%Invalid duration. Use &e30s&7, &e5m&7, or &e1h&7. Minimum %min%, maximum %max%.";
            case "already-scheduled" ->
                    "%prefix%A reboot is already scheduled for &e%server%&7. Use &e/reboot cancel&7 first.";
            case "restart-in-progress" -> "%prefix%&e%server% &7is already restarting.";
            case "nothing-to-cancel" -> "%prefix%There is no pending reboot for &e%server%&7.";
            case "too-late-to-cancel" ->
                    "%prefix%The reboot for &e%server% &7has already started and cannot be cancelled.";
            case "cancelled" -> "%prefix%The reboot for &e%server% &7has been cancelled.";
            case "scheduled" ->
                    "%prefix%&e%server% &7will reboot in &c%time%&7. Finish what you are doing and wait to be moved to hub.";
            case "one-minute" -> "%prefix%&e%server% &7will reboot in &c1 minute&7.";
            case "countdown" -> "%prefix%&e%server% &7rebooting in &c%seconds%s&7.";
            case "restarting" ->
                    "%prefix%&e%server% &7is restarting now. You have been moved to hub and will be returned when it is ready.";
            case "queued-waiting" ->
                    "%prefix%&e%server% &7is still restarting. Wait on hub; you will be sent back automatically.";
            case "returned" -> "%prefix%&e%server% &7is back. Sending you now.";
            case "failed" -> "%prefix%&e%server% &7did not come back in time. Stay on hub and tell an admin.";
            case "server-unavailable" -> "%prefix%&e%server% &7is restarting. You cannot join it yet.";
            case "hub-missing" -> "%prefix%Hub server &e%hub% &7is not configured on the proxy.";
            default -> key;
        };
        text = text.replace("%prefix%", "&8[&cReboot&8] &7");
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace(replacements[i], replacements[i + 1]);
        }
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    private void saveDefault(String name) {
        if (!getDataFolder().exists() && !getDataFolder().mkdirs()) {
            getLogger().warning("Could not create data folder " + getDataFolder());
        }
        File file = new File(getDataFolder(), name);
        if (file.exists()) {
            return;
        }
        try (InputStream in = getResourceAsStream(name)) {
            if (in == null) {
                getLogger().severe("Missing jar resource " + name);
                return;
            }
            Files.copy(in, file.toPath());
        } catch (IOException exception) {
            getLogger().log(Level.SEVERE, "Could not save " + name, exception);
        }
    }

    private Configuration loadYaml(String name) {
        File file = new File(getDataFolder(), name);
        try {
            return ConfigurationProvider.getProvider(YamlConfiguration.class).load(file);
        } catch (IOException exception) {
            getLogger().log(Level.SEVERE, "Could not load " + name, exception);
            return new Configuration();
        }
    }
}
