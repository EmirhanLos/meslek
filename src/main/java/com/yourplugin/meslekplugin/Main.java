package com.yourplugin.meslekplugin;

import com.yourplugin.meslekplugin.commands.*;
import com.yourplugin.meslekplugin.listeners.*;
import com.yourplugin.meslekplugin.managers.*;
import com.yourplugin.meslekplugin.placeholders.MeslekPlaceholders;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class Main extends JavaPlugin {

    private static Main instance;
    private JobManager jobManager;
    private ItemManager itemManager;
    private LocationManager locationManager;
    private EconomyManager economyManager;
    private CooldownManager cooldownManager;
    private Set<UUID> jailedPlayers = new HashSet<>();

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        // Managers
        this.itemManager = new ItemManager(this);
        this.locationManager = new LocationManager(this);
        this.jobManager = new JobManager(this);
        this.economyManager = new EconomyManager(this);
        this.cooldownManager = new CooldownManager(this);

        // Commands
        getCommand("meslek").setExecutor(new GUICommand(this));
        getCommand("meslekdoktor").setExecutor(new CommandManager(this));
        getCommand("meslekhacker").setExecutor(new CommandManager(this));
        getCommand("meslekpolis").setExecutor(new CommandManager(this));
        getCommand("meslekcopcu").setExecutor(new CommandManager(this));
        getCommand("setbandaj").setExecutor(new AdminCommands(this));
        getCommand("settablet").setExecutor(new AdminCommands(this));
        getCommand("setkelepce").setExecutor(new AdminCommands(this));
        getCommand("setatm").setExecutor(new AdminCommands(this));
        getCommand("setbank").setExecutor(new AdminCommands(this));
        getCommand("setcop").setExecutor(new AdminCommands(this));
        getCommand("sethapis").setExecutor(new AdminCommands(this));

        // Events
        getServer().getPluginManager().registerEvents(new GUIListener(this), this);
        getServer().getPluginManager().registerEvents(new JobListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new JailListener(this), this);

        // PlaceholderAPI
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new MeslekPlaceholders(this).register();
            getLogger().info("PlaceholderAPI entegre edildi!");
        }

        getLogger().info("MeslekPlugin başarıyla yüklendi!");
    }

    @Override
    public boolean onCommand(org.bukkit.command.CommandSender sender, org.bukkit.command.Command cmd, String label, String[] args) {
        if (cmd.getName().equalsIgnoreCase("meslek") && args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("meslekplugin.admin")) {
                sender.sendMessage("§cYetkin yok!");
                return true;
            }
            reloadConfig();
            locationManager = new LocationManager(this);
            sender.sendMessage("§aMeslekPlugin başarıyla reload edildi!");
            return true;
        }
        return false;
    }

    @Override
    public void onDisable() {
        if (locationManager != null) locationManager.saveLocations();
        getLogger().info("MeslekPlugin kapatıldı.");
    }

    public static Main getInstance() { return instance; }
    public JobManager getJobManager() { return jobManager; }
    public ItemManager getItemManager() { return itemManager; }
    public LocationManager getLocationManager() { return locationManager; }
    public EconomyManager getEconomyManager() { return economyManager; }
    public CooldownManager getCooldownManager() { return cooldownManager; }
    public Set<UUID> getJailedPlayers() { return jailedPlayers; }
    public boolean isJailed(Player player) { return jailedPlayers.contains(player.getUniqueId()); }
}