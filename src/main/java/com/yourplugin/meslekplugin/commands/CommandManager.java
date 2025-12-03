// CommandManager.java (değişmedi)
package com.yourplugin.meslekplugin.commands;

import com.yourplugin.meslekplugin.Main;
import com.yourplugin.meslekplugin.managers.JobManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandManager implements CommandExecutor {

    private final Main plugin;
    private final JobManager jobManager;

    public CommandManager(Main plugin) {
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

        switch (command.getName().toLowerCase()) {
            case "meslekdoktor":
                jobManager.setPlayerJob(player, "Doktor");
                player.getInventory().addItem(plugin.getItemManager().getBandageItem());
                player.sendMessage(ChatColor.GREEN + "Doktor mesleğini seçtiniz! Size 10 bandaj verildi.");
                break;
                
            case "meslekhacker":
                jobManager.setPlayerJob(player, "Hacker");
                player.getInventory().addItem(plugin.getItemManager().getTabletItem());
                player.sendMessage(ChatColor.GREEN + "Hacker mesleğini seçtiniz! Size 1 tablet verildi.");
                break;
                
            case "meslekpolis":
                jobManager.setPlayerJob(player, "Polis");
                player.getInventory().addItem(plugin.getItemManager().getHandcuffItem());
                player.sendMessage(ChatColor.GREEN + "Polis mesleğini seçtiniz! Size 1 kelepçe verildi.");
                break;
                
            case "meslekcopcu":
                jobManager.setPlayerJob(player, "Çöpçü");
                player.sendMessage(ChatColor.GREEN + "Çöpçü mesleğini seçtiniz!");
                break;
                
            default:
                player.sendMessage(ChatColor.RED + "Bilinmeyen komut!");
                break;
        }

        return true;
    }
}