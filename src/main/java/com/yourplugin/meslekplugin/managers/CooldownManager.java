// CooldownManager.java
package com.yourplugin.meslekplugin.managers;

import com.yourplugin.meslekplugin.Main;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.UUID;

public class CooldownManager {

    private final Main plugin;
    private HashMap<UUID, Long> robberyCooldowns;
    private HashMap<UUID, Long> trashCooldowns;
    private HashMap<UUID, Long> bandageCooldowns;
    private HashMap<Location, Long> locationRobberyCooldowns;

    private long ROBBERY_COOLDOWN;
    private long TRASH_COOLDOWN;
    private long BANDAGE_COOLDOWN;
    private long LOCATION_ROBBERY_COOLDOWN;

    public CooldownManager(Main plugin) {
        this.plugin = plugin;
        this.ROBBERY_COOLDOWN = plugin.getConfig().getLong("cooldowns.robbery", 300) * 1000;
        this.TRASH_COOLDOWN = plugin.getConfig().getLong("cooldowns.trash", 120) * 1000;
        this.BANDAGE_COOLDOWN = plugin.getConfig().getLong("cooldowns.bandage", 30) * 1000;
        this.LOCATION_ROBBERY_COOLDOWN = plugin.getConfig().getLong("cooldowns.robbery_location", 120) * 1000;
        this.robberyCooldowns = new HashMap<>();
        this.trashCooldowns = new HashMap<>();
        this.bandageCooldowns = new HashMap<>();
        this.locationRobberyCooldowns = new HashMap<>();
    }

    public boolean isOnRobberyCooldown(Player player) {
        if (!robberyCooldowns.containsKey(player.getUniqueId())) {
            return false;
        }
        long timeLeft = robberyCooldowns.get(player.getUniqueId()) - System.currentTimeMillis();
        return timeLeft > 0;
    }

    public long getRobberyCooldownLeft(Player player) {
        if (!robberyCooldowns.containsKey(player.getUniqueId())) {
            return 0;
        }
        long timeLeft = robberyCooldowns.get(player.getUniqueId()) - System.currentTimeMillis();
        return Math.max(0, timeLeft);
    }

    public void setRobberyCooldown(Player player) {
        robberyCooldowns.put(player.getUniqueId(), System.currentTimeMillis() + ROBBERY_COOLDOWN);
    }

    public boolean isOnBandageCooldown(Player player) {
        if (!bandageCooldowns.containsKey(player.getUniqueId())) {
            return false;
        }
        long timeLeft = bandageCooldowns.get(player.getUniqueId()) - System.currentTimeMillis();
        return timeLeft > 0;
    }

    public long getBandageCooldownLeft(Player player) {
        if (!bandageCooldowns.containsKey(player.getUniqueId())) {
            return 0;
        }
        long timeLeft = bandageCooldowns.get(player.getUniqueId()) - System.currentTimeMillis();
        return Math.max(0, timeLeft);
    }

    public void setBandageCooldown(Player player) {
        bandageCooldowns.put(player.getUniqueId(), System.currentTimeMillis() + BANDAGE_COOLDOWN);
    }

    public boolean isOnLocationRobberyCooldown(Location loc) {
        if (!locationRobberyCooldowns.containsKey(loc)) {
            return false;
        }
        long timeLeft = locationRobberyCooldowns.get(loc) - System.currentTimeMillis();
        return timeLeft > 0;
    }

    public long getLocationRobberyCooldownLeft(Location loc) {
        if (!locationRobberyCooldowns.containsKey(loc)) {
            return 0;
        }
        long timeLeft = locationRobberyCooldowns.get(loc) - System.currentTimeMillis();
        return Math.max(0, timeLeft);
    }

    public void setLocationRobberyCooldown(Location loc) {
        locationRobberyCooldowns.put(loc, System.currentTimeMillis() + LOCATION_ROBBERY_COOLDOWN);
    }

    public void removeCooldowns(Player player) {
        robberyCooldowns.remove(player.getUniqueId());
        trashCooldowns.remove(player.getUniqueId());
        bandageCooldowns.remove(player.getUniqueId());
    }
}