// Güncellenmiş: src/main/java/com/yourplugin/meslekplugin/listeners/GUIListener.java
package com.yourplugin.meslekplugin.listeners;

import com.yourplugin.meslekplugin.Main;
import com.yourplugin.meslekplugin.managers.ItemManager;
import com.yourplugin.meslekplugin.managers.JobManager;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class GUIListener implements Listener {

    private final Main plugin;
    private final JobManager jobManager;
    private final ItemManager itemManager;

    public GUIListener(Main plugin) {
        this.plugin = plugin;
        this.jobManager = plugin.getJobManager();
        this.itemManager = plugin.getItemManager();
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(ChatColor.GOLD + "✦ Meslek Seçimi ✦")) return;

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        int slot = event.getRawSlot();
        String selectedJob = null;

        switch (slot) {
            case 10: selectedJob = "Doktor"; break;
            case 12: selectedJob = "Hacker"; break;
            case 14: selectedJob = "Polis"; break;
            case 16: selectedJob = "Çöpçü"; break;
        }

        if (selectedJob != null) {
            String currentJob = jobManager.getPlayerJob(player);
            if (!currentJob.equals("İşsiz")) {
                player.sendMessage(ChatColor.YELLOW + "Eski mesleğiniz (" + currentJob + ") değiştiriliyor.");
            }

            jobManager.setPlayerJob(player, selectedJob);

            // Item ver ve ses çal
            switch (selectedJob) {
                case "Doktor":
                    if (itemManager.getBandageItem() != null) player.getInventory().addItem(itemManager.getBandageItem());
                    player.sendMessage(ChatColor.GREEN + "✅ Doktor mesleğini seçtiniz! Bandaj verildi.");
                    break;
                case "Hacker":
                    if (itemManager.getTabletItem() != null) player.getInventory().addItem(itemManager.getTabletItem());
                    player.sendMessage(ChatColor.GREEN + "✅ Hacker mesleğini seçtiniz! Tablet verildi.");
                    break;
                case "Polis":
                    if (itemManager.getHandcuffItem() != null) player.getInventory().addItem(itemManager.getHandcuffItem());
                    player.sendMessage(ChatColor.GREEN + "✅ Polis mesleğini seçtiniz! Kelepçe verildi.");
                    break;
                case "Çöpçü":
                    player.sendMessage(ChatColor.GREEN + "✅ Çöpçü mesleğini seçtiniz!");
                    break;
            }

            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.2f);
            player.closeInventory();
        }
    }
}