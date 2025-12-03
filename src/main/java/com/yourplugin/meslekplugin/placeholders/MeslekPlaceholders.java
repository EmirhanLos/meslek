// MeslekPlaceholders.java (değişmedi)
package com.yourplugin.meslekplugin.placeholders;

import com.yourplugin.meslekplugin.Main;
import com.yourplugin.meslekplugin.managers.JobManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MeslekPlaceholders extends PlaceholderExpansion {

    private final Main plugin;

    public MeslekPlaceholders(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public String getIdentifier() {
        return "meslekplugin";
    }

    @Override
    @NotNull
    public String getAuthor() {
        return "Mystic"; // plugin.yml'deki author ile aynı
    }

    @Override
    @NotNull
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true; // Kalıcı olmasını sağlar
    }

    @Override
    @Nullable
    public String onRequest(OfflinePlayer player, @NotNull String identifier) {
        if (player == null) {
            return null;
        }

        JobManager jobManager = plugin.getJobManager();

        if (identifier.equals("job")) {
            if (player.isOnline()) {
                Player onlinePlayer = player.getPlayer();
                String job = jobManager.getPlayerJob(onlinePlayer);
                return job != null ? job : "Yok";
            } else {
                return "Yok"; // Çevrimdışı oyuncular için "Yok" döndür
            }
        }

        return null; // Tanınmayan placeholder
    }
}