package com.yourplugin.meslekplugin.commands;

import com.yourplugin.meslekplugin.Main;
import com.yourplugin.meslekplugin.managers.ItemManager;
import com.yourplugin.meslekplugin.managers.LocationManager;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AdminCommands implements CommandExecutor {

    private final Main plugin;
    private final ItemManager itemManager;
    private final LocationManager locationManager;

    public AdminCommands(Main plugin) {
        this.plugin = plugin;
        this.itemManager = plugin.getItemManager();
        this.locationManager = plugin.getLocationManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Bu komut sadece oyuncular tarafından kullanılabilir!");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("meslekplugin.admin")) {
            player.sendMessage(ChatColor.RED + "Bu komutu kullanmak için yetkiniz yok!");
            return true;
        }

        Block target = player.getTargetBlock(null, 5);
        if (target == null || target.getType().isAir()) {
            player.sendMessage(ChatColor.RED + "Lütfen geçerli bir bloğa bakın!");
            return true;
        }
        Location loc = target.getLocation();

        switch (command.getName().toLowerCase()) {
            case "setbandaj":
                itemManager.setBandageItem(player.getInventory().getItemInMainHand());
                player.sendMessage(ChatColor.GREEN + "Bandaj itemi ayarlandı!");
                break;

            case "removebandaj":
                itemManager.removeBandageItem();
                player.sendMessage(ChatColor.GREEN + "Bandaj itemi kaldırıldı!");
                break;

            case "settablet":
                itemManager.setTabletItem(player.getInventory().getItemInMainHand());
                player.sendMessage(ChatColor.GREEN + "Tablet itemi ayarlandı!");
                break;

            case "removetablet":
                itemManager.removeTabletItem();
                player.sendMessage(ChatColor.GREEN + "Tablet itemi kaldırıldı!");
                break;

            case "setkelepce":
                itemManager.setHandcuffItem(player.getInventory().getItemInMainHand());
                player.sendMessage(ChatColor.GREEN + "Kelepçe itemi ayarlandı!");
                break;

            case "removekelepce":
                itemManager.removeHandcuffItem();
                player.sendMessage(ChatColor.GREEN + "Kelepçe itemi kaldırıldı!");
                break;

            case "setatm":
                locationManager.addATM(loc);
                locationManager.saveLocations();
                player.sendMessage(ChatColor.GREEN + "ATM eklendi ve tabela oluşturuldu!");
                break;

            case "setbank":
                locationManager.addBank(loc);
                locationManager.saveLocations();
                player.sendMessage(ChatColor.GREEN + "Banka eklendi ve tabela oluşturuldu!");
                break;

            case "setcop":
                locationManager.addTrash(loc);
                locationManager.saveLocations();
                player.sendMessage(ChatColor.GREEN + "Çöp kutusu eklendi ve tabela oluşturuldu!");
                break;

            case "sethapis":
                locationManager.setJail(player.getLocation());
                locationManager.saveLocations();
                player.sendMessage(ChatColor.GREEN + "Hapishane konumu ayarlandı!");
                break;

            default:
                player.sendMessage(ChatColor.RED + "Bilinmeyen komut!");
                break;
        }
        return true;
    }
}