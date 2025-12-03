package com.yourplugin.meslekplugin.managers;

import com.yourplugin.meslekplugin.Main;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.data.type.WallSign;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;

public class LocationManager {

    private final Main plugin;
    private final FileConfiguration config;

    private final Map<Location, Long> atmCooldowns = new HashMap<>();
    private final Map<Location, Long> bankCooldowns = new HashMap<>();
    private final Map<Location, Long> trashCooldowns = new HashMap<>();
    private Location jailLocation;

    public LocationManager(Main plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
        loadLocations();
    }

    private void loadLocations() {
        loadMap("locations.atm", atmCooldowns);
        loadMap("locations.bank", bankCooldowns);
        loadMap("locations.trash", trashCooldowns);

        if (config.contains("locations.jail")) {
            jailLocation = stringToLocation(config.getString("locations.jail"));
        }
    }

    private void loadMap(String path, Map<Location, Long> map) {
        if (!config.contains(path)) return;
        for (String key : config.getConfigurationSection(path).getKeys(false)) {
            String locStr = config.getString(path + "." + key + ".loc");
            long cooldown = config.getLong(path + "." + key + ".cooldown", 0);
            Location loc = stringToLocation(locStr);
            if (loc != null) {
                map.put(loc, cooldown);
                updateSign(loc, cooldown, getType(map));
            }
        }
    }

    public void saveLocations() {
        saveMap("locations.atm", atmCooldowns);
        saveMap("locations.bank", bankCooldowns);
        saveMap("locations.trash", trashCooldowns);
        if (jailLocation != null) config.set("locations.jail", locationToString(jailLocation));
        plugin.saveConfig();
    }

    private void saveMap(String path, Map<Location, Long> map) {
        config.set(path, null);
        int i = 0;
        for (Map.Entry<Location, Long> e : map.entrySet()) {
            config.set(path + "." + i + ".loc", locationToString(e.getKey()));
            config.set(path + "." + i + ".cooldown", e.getValue());
            i++;
        }
    }

    private String locationToString(Location loc) {
        return loc.getWorld().getName() + "," + loc.getBlockX() + "," + loc.getBlockY() + "," + loc.getBlockZ();
    }

    private Location stringToLocation(String s) {
        String[] p = s.split(",");
        World w = Bukkit.getWorld(p[0]);
        if (w == null) return null;
        return new Location(w, Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]));
    }

    public void addATM(Location loc) { atmCooldowns.put(loc, 0L); createSign(loc, "atm"); }
    public void addBank(Location loc) { bankCooldowns.put(loc, 0L); createSign(loc, "bank"); }
    public void addTrash(Location loc) { trashCooldowns.put(loc, 0L); createSign(loc, "trash"); }

    private void createSign(Location loc, String type) {
        Block b = loc.getBlock().getRelative(0, 1, 0);
        if (!(b.getState() instanceof Sign)) {
            b.setType(Material.OAK_WALL_SIGN);
            WallSign data = (WallSign) b.getBlockData();
            data.setFacing(loc.getBlock().getFace(b.getRelative(0, -1, 0)));
            b.setBlockData(data);
        }
        updateSign(loc, 0, type);
    }

    public void updateSign(Location loc, long endTime, String type) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            Block b = loc.getBlock().getRelative(0, 1, 0);
            if (!(b.getState() instanceof Sign)) return;
            Sign sign = (Sign) b.getState();

            String l1 = ChatColor.translateAlternateColorCodes('&', config.getString("signs." + type + ".line1", ""));
            String l2 = ChatColor.translateAlternateColorCodes('&', config.getString("signs." + type + ".line2", ""));
            String avail = ChatColor.translateAlternateColorCodes('&', config.getString("signs." + type + ".available", ""));
            String cd = ChatColor.translateAlternateColorCodes('&', config.getString("signs." + type + ".cooldown", ""));

            sign.setLine(0, l1);
            sign.setLine(1, l2);
            if (endTime <= System.currentTimeMillis()) {
                sign.setLine(2, avail);
                sign.setLine(3, "");
            } else {
                long sec = (endTime - System.currentTimeMillis()) / 1000;
                sign.setLine(2, cd.replace("%time%", String.valueOf(sec)));
                sign.setLine(3, "");
            }
            sign.update();
        });
    }

    public boolean isOnCooldown(Location loc) {
        Long t = getMap(loc).get(loc);
        return t != null && t > System.currentTimeMillis();
    }

    public long getCooldownLeft(Location loc) {
        Long t = getMap(loc).get(loc);
        return t != null && t > System.currentTimeMillis() ? (t - System.currentTimeMillis()) / 1000 : 0;
    }

    public void setCooldown(Location loc, int seconds, String type) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        getMap(loc).put(loc, end);
        updateSign(loc, end, type);
        saveLocations();
    }

    private Map<Location, Long> getMap(Location loc) {
        if (atmCooldowns.containsKey(loc)) return atmCooldowns;
        if (bankCooldowns.containsKey(loc)) return bankCooldowns;
        return trashCooldowns;
    }

    private String getType(Map<Location, Long> map) {
        if (map == atmCooldowns) return "atm";
        if (map == bankCooldowns) return "bank";
        return "trash";
    }

    public boolean isATM(Location l) { return atmCooldowns.containsKey(l); }
    public boolean isBank(Location l) { return bankCooldowns.containsKey(l); }
    public boolean isTrashCan(Location l) { return trashCooldowns.containsKey(l); }

    public Location getJailLocation() { return jailLocation; }
    public void setJail(Location loc) { this.jailLocation = loc; }
}