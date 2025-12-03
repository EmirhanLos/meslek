package com.yourplugin.meslekplugin.tasks;

import com.yourplugin.meslekplugin.Main;
import com.yourplugin.meslekplugin.listeners.PlayerInteractListener;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;

public class TrashCollectionTask extends BukkitRunnable {

    private final Main plugin;
    private final Player player;
    private final PlayerInteractListener listener;
    private int timeLeft = 5;

    public TrashCollectionTask(Main plugin, Player player, PlayerInteractListener listener) {
        this.plugin = plugin;
        this.player = player;
        this.listener = listener;
    }

    @Override
    public void run() {
        if (timeLeft <= 0) {
            player.sendTitle(ChatColor.GREEN + "Çöp Toplama Tamamlandı!", "", 10, 70, 20);

            int min = plugin.getConfig().getInt("jobs.garbage-collector.min-money", 100);
            int max = plugin.getConfig().getInt("jobs.garbage-collector.max-money", 400);
            int money = new Random().nextInt(max - min + 1) + min;

            plugin.getEconomyManager().depositPlayer(player, money);
            player.sendMessage(ChatColor.GREEN + "Çöp topladın! " + ChatColor.GOLD + String.valueOf(money) + ChatColor.GREEN + " TL kazandın!");

            listener.setCollectingTrash(player, false);
            this.cancel();
            return;
        }

        player.sendTitle(
        ChatColor.GREEN + "Çöp Toplanıyor",
        ChatColor.YELLOW + String.valueOf(timeLeft) + " saniye",
        0,
        20,
        0
);
        timeLeft--;
    }
}