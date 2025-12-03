// Güncellenmiş: src/main/java/com/yourplugin/meslekplugin/commands/GUICommand.java
package com.yourplugin.meslekplugin.commands;

import com.yourplugin.meslekplugin.Main;
import com.yourplugin.meslekplugin.managers.JobManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class GUICommand implements CommandExecutor {

    private final Main plugin;
    private final JobManager jobManager;

    public GUICommand(Main plugin) {
        this.plugin = plugin;
        this.jobManager = plugin.getJobManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Bu komut sadece oyuncular tarafından kullanılabilir!");
            return true;
        }

        Player player = (Player) sender;
        openMeslekGUI(player);
        return true;
    }

    public void openMeslekGUI(Player player) {
        String currentJob = jobManager.getPlayerJob(player);
        Inventory gui = Bukkit.createInventory(null, 27, ChatColor.GOLD + "✦ Meslek Seçimi ✦");

        // Şık border ve filler
        ItemStack border = createItem(Material.LIGHT_BLUE_STAINED_GLASS_PANE, " ", null);
        ItemStack filler = createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);
        
        // Border slotları (0-8, 18-26, yanlar)
        for (int i : new int[]{0,1,2,3,4,5,6,7,8,9,17,18,19,20,21,22,23,24,25,26}) {
            gui.setItem(i, border);
        }
        // İç dolgu
        for (int i : new int[]{4,13,22}) {
            gui.setItem(i, filler);
        }

        // Doktor (slot 10) - Şık ikon: Experience Bottle
        List<String> doktorLore = Arrays.asList(
                ChatColor.GRAY + "▸ Ayağı kırık oyuncuları tedavi et!",
                ChatColor.GRAY + "▸ Bandaj ile hızlı iyileştirme!",
                "",
                (currentJob.equals("Doktor") ? ChatColor.GREEN + "✦ SEÇİLİ ✦" : ChatColor.YELLOW + "Tıkla ve seç!")
        );
        ItemStack doktor = createGlowingItem(Material.EXPERIENCE_BOTTLE, ChatColor.GREEN + "⚕ Doktor", doktorLore);
        gui.setItem(10, doktor);

        // Hacker (slot 12) - Şık ikon: Ender Eye
        List<String> hackerLore = Arrays.asList(
                ChatColor.GRAY + "▸ Banka ve ATM soygunu yap!",
                ChatColor.GRAY + "▸ 100-1500 TL kazan!",
                "",
                (currentJob.equals("Hacker") ? ChatColor.GREEN + "✦ SEÇİLİ ✦" : ChatColor.YELLOW + "Tıkla ve seç!")
        );
        ItemStack hacker = createGlowingItem(Material.ENDER_EYE, ChatColor.DARK_PURPLE + "💻 Hacker", hackerLore);
        gui.setItem(12, hacker);

        // Polis (slot 14) - Şık ikon: Iron Sword
        List<String> polisLore = Arrays.asList(
                ChatColor.GRAY + "▸ Soyguncuları kelepçe ile tutukla!",
                ChatColor.GRAY + "▸ +450 TL ödül al!",
                "",
                (currentJob.equals("Polis") ? ChatColor.GREEN + "✦ SEÇİLİ ✦" : ChatColor.YELLOW + "Tıkla ve seç!")
        );
        ItemStack polis = createGlowingItem(Material.IRON_SWORD, ChatColor.BLUE + "👮 Polis", polisLore);
        gui.setItem(14, polis);

        // Çöpçü (slot 16) - Şık ikon: Bone
        List<String> copcuLore = Arrays.asList(
                ChatColor.GRAY + "▸ Çöp kutularından para topla!",
                ChatColor.GRAY + "▸ 100-400 TL kazan!",
                "",
                (currentJob.equals("Çöpçü") ? ChatColor.GREEN + "✦ SEÇİLİ ✦" : ChatColor.YELLOW + "Tıkla ve seç!")
        );
        ItemStack copcu = createGlowingItem(Material.BONE, ChatColor.DARK_GREEN + "🗑️ Çöpçü", copcuLore);
        gui.setItem(16, copcu);

        // Mevcut Meslek Göstergesi (slot 13, ortada)
        if (!currentJob.equals("İşsiz")) {
            ItemStack current = createItem(Material.NAME_TAG, ChatColor.AQUA + "Mevcut: " + currentJob, 
                    Arrays.asList(ChatColor.GRAY + "Yeni meslek seçmek için tıkla!"));
            gui.setItem(13, current);
        } else {
            gui.setItem(13, filler);
        }

        player.openInventory(gui);
    }

    private ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        if (lore != null) meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createGlowingItem(Material material, String name, List<String> lore) {
        ItemStack item = createItem(material, name, lore);
        ItemMeta meta = item.getItemMeta();
        meta.addEnchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        item.setItemMeta(meta);
        return item;
    }
}