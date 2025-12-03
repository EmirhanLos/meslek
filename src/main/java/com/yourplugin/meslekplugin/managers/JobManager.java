// JobManager.java (değişmedi)
package com.yourplugin.meslekplugin.managers;

import com.yourplugin.meslekplugin.Main;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.UUID;

public class JobManager {

    private final Main plugin;
    private final FileConfiguration config;
    private HashMap<UUID, String> playerJobs;

    public JobManager(Main plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
        this.playerJobs = new HashMap<>();
        loadPlayerJobs();
    }

    private void loadPlayerJobs() {
        if (config.contains("playerJobs")) {
            for (String key : config.getConfigurationSection("playerJobs").getKeys(false)) {
                UUID uuid = UUID.fromString(key);
                String job = config.getString("playerJobs." + key);
                playerJobs.put(uuid, job);
            }
        }
    }

    private void savePlayerJobs() {
        for (UUID uuid : playerJobs.keySet()) {
            config.set("playerJobs." + uuid.toString(), playerJobs.get(uuid));
        }
        plugin.saveConfig();
    }

    public void setPlayerJob(Player player, String job) {
        // Eski mesleği kontrol et ve gerekirse kaldır
        if (playerJobs.containsKey(player.getUniqueId())) {
            String oldJob = playerJobs.get(player.getUniqueId());
            player.sendMessage(ChatColor.YELLOW + "Eski mesleğiniz (" + oldJob + ") kaldırıldı.");
        }

        playerJobs.put(player.getUniqueId(), job);
        savePlayerJobs();
        
        // Scoreboard güncellemesi
        updatePlayerScoreboard(player);
    }

    public String getPlayerJob(Player player) {
        return playerJobs.getOrDefault(player.getUniqueId(), "İşsiz");
    }

    public boolean hasJob(Player player, String job) {
        return getPlayerJob(player).equals(job);
    }

    public void removePlayerJob(Player player) {
        playerJobs.remove(player.getUniqueId());
        savePlayerJobs();
        updatePlayerScoreboard(player);
    }

    private void updatePlayerScoreboard(Player player) {
        // AnimatedScoreboard entegrasyonu
        // Bu kısım AnimatedScoreboard API'sine göre özelleştirilmelidir
        String job = getPlayerJob(player);
        // Scoreboard güncelleme kodları buraya gelecek
    }
}