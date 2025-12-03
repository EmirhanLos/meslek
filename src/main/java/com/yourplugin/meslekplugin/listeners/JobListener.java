// JobListener.java (değişmedi)
package com.yourplugin.meslekplugin.listeners;

import com.yourplugin.meslekplugin.Main;
import com.yourplugin.meslekplugin.managers.JobManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class JobListener implements Listener {

    private final Main plugin;
    private final JobManager jobManager;
    private final Map<UUID, Boolean> brokenLegs = new HashMap<>();

    public JobListener(Main plugin) {
        this.plugin = plugin;
        this.jobManager = plugin.getJobManager();
    }

    @EventHandler
    public void onPlayerDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            
            if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
                if (player.getFallDistance() >= 5) {
                    brokenLegs.put(player.getUniqueId(), true);
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, Integer.MAX_VALUE, 1, false, false));
                    player.sendTitle(ChatColor.RED + "Ayağın kırıldı", "", 10, 70, 20);
                }
            }
        }
    }

    public boolean hasBrokenLeg(Player player) {
        return brokenLegs.getOrDefault(player.getUniqueId(), false);
    }

    public void healBrokenLeg(Player player) {
        brokenLegs.remove(player.getUniqueId());
        player.removePotionEffect(PotionEffectType.SLOW);
        player.sendTitle("", "", 0, 1, 0);
    }
}