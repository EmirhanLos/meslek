// EconomyManager.java (güncellenmiş hali)
package com.yourplugin.meslekplugin.managers;

import com.yourplugin.meslekplugin.Main;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

/**
 * Vault Economy entegrasyonu.
 * Deposit, withdraw ve balance işlemleri için wrapper.
 */
public class EconomyManager {

    private final Main plugin;
    private Economy economy;

    public EconomyManager(Main plugin) {
        this.plugin = plugin;
        if (!setupEconomy()) {
            plugin.getLogger().severe("Vault bulunamadı veya economy sağlayıcısı yok! Ekonomi özellikleri devre dışı.");
        }
    }

    private boolean setupEconomy() {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return economy != null;
    }

    public boolean isEconomyEnabled() {
        return economy != null;
    }

    public boolean depositPlayer(Player player, double amount) {
        if (!isEconomyEnabled() || player == null) return false;
        EconomyResponse resp = economy.depositPlayer((OfflinePlayer) player, amount);
        return resp.transactionSuccess();
    }

    public boolean withdrawPlayer(Player player, double amount) {
        if (!isEconomyEnabled() || player == null) return false;
        EconomyResponse resp = economy.withdrawPlayer((OfflinePlayer) player, amount);
        return resp.transactionSuccess();
    }

    public double getBalance(Player player) {
        if (!isEconomyEnabled() || player == null) return 0.0;
        return economy.getBalance((OfflinePlayer) player);
    }

    public String format(double amount) {
        if (!isEconomyEnabled()) return String.valueOf(amount);
        return economy.format(amount);
    }
}