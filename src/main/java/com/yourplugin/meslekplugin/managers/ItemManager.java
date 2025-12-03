// ItemManager.java (değişmedi, ama tam hali için)
package com.yourplugin.meslekplugin.managers;

import com.yourplugin.meslekplugin.Main;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class ItemManager {

    private final Main plugin;
    private final FileConfiguration config;
    
    private ItemStack bandageItem;
    private ItemStack tabletItem;
    private ItemStack handcuffItem;

    public ItemManager(Main plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
        loadItems();
    }

    private void loadItems() {
        // Bandaj itemini yükle
        if (config.contains("custom-items.bandage")) {
            Material material = Material.getMaterial(config.getString("custom-items.bandage.material", "PAPER"));
            bandageItem = createItem(material, 
                ChatColor.translateAlternateColorCodes('&', config.getString("custom-items.bandage.name", "&aBandaj")),
                Arrays.asList(ChatColor.translateAlternateColorCodes('&', config.getString("custom-items.bandage.lore", "&7Doktorlar tarafından kullanılır"))));
        } else {
            bandageItem = createItem(Material.PAPER, "§aBandaj", Arrays.asList("§7Doktorlar tarafından kullanılır"));
        }

        // Tablet itemini yükle
        if (config.contains("custom-items.tablet")) {
            Material material = Material.getMaterial(config.getString("custom-items.tablet.material", "CLOCK"));
            tabletItem = createItem(material, 
                ChatColor.translateAlternateColorCodes('&', config.getString("custom-items.tablet.name", "&9Hacker Tableti")),
                Arrays.asList(ChatColor.translateAlternateColorCodes('&', config.getString("custom-items.tablet.lore", "&7Bankaları soymak için kullanılır"))));
        } else {
            tabletItem = createItem(Material.CLOCK, "§9Hacker Tableti", Arrays.asList("§7Bankaları soymak için kullanılır"));
        }

        // Kelepçe itemini yükle
        if (config.contains("custom-items.handcuff")) {
            Material material = Material.getMaterial(config.getString("custom-items.handcuff.material", "IRON_INGOT"));
            handcuffItem = createItem(material, 
                ChatColor.translateAlternateColorCodes('&', config.getString("custom-items.handcuff.name", "&6Kelepçe")),
                Arrays.asList(ChatColor.translateAlternateColorCodes('&', config.getString("custom-items.handcuff.lore", "&7Suçluları tutuklamak için"))));
        } else {
            handcuffItem = createItem(Material.IRON_INGOT, "§6Kelepçe", Arrays.asList("§7Suçluları tutuklamak için"));
        }
    }

    private ItemStack createItem(Material material, String name, java.util.List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    public void setBandageItem(ItemStack item) {
        if (item != null && !item.getType().isAir()) {
            bandageItem = item.clone();
            ItemMeta meta = bandageItem.getItemMeta();
            meta.setDisplayName("§aBandaj");
            meta.setLore(Arrays.asList("§7Doktorlar tarafından kullanılır"));
            bandageItem.setItemMeta(meta);
            config.set("custom-items.bandage.material", item.getType().name());
            plugin.saveConfig();
        }
    }

    public void setTabletItem(ItemStack item) {
        if (item != null && !item.getType().isAir()) {
            tabletItem = item.clone();
            ItemMeta meta = tabletItem.getItemMeta();
            meta.setDisplayName("§9Hacker Tableti");
            meta.setLore(Arrays.asList("§7Bankaları soymak için kullanılır"));
            tabletItem.setItemMeta(meta);
            config.set("custom-items.tablet.material", item.getType().name());
            plugin.saveConfig();
        }
    }

    public void setHandcuffItem(ItemStack item) {
        if (item != null && !item.getType().isAir()) {
            handcuffItem = item.clone();
            ItemMeta meta = handcuffItem.getItemMeta();
            meta.setDisplayName("§6Kelepçe");
            meta.setLore(Arrays.asList("§7Suçluları tutuklamak için"));
            handcuffItem.setItemMeta(meta);
            config.set("custom-items.handcuff.material", item.getType().name());
            plugin.saveConfig();
        }
    }

    public void removeBandageItem() {
        bandageItem = null;
        config.set("custom-items.bandage", null);
        plugin.saveConfig();
    }

    public void removeTabletItem() {
        tabletItem = null;
        config.set("custom-items.tablet", null);
        plugin.saveConfig();
    }

    public void removeHandcuffItem() {
        handcuffItem = null;
        config.set("custom-items.handcuff", null);
        plugin.saveConfig();
    }

    public ItemStack getBandageItem() {
        return bandageItem != null ? bandageItem.clone() : null;
    }

    public ItemStack getTabletItem() {
        return tabletItem != null ? tabletItem.clone() : null;
    }

    public ItemStack getHandcuffItem() {
        return handcuffItem != null ? handcuffItem.clone() : null;
    }

    public boolean isBandageItem(ItemStack item) {
        return bandageItem != null && item.isSimilar(bandageItem);
    }

    public boolean isTabletItem(ItemStack item) {
        return tabletItem != null && item.isSimilar(tabletItem);
    }

    public boolean isHandcuffItem(ItemStack item) {
        return handcuffItem != null && item.isSimilar(handcuffItem);
    }
}