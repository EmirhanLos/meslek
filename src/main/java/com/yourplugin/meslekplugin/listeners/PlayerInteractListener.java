package com.yourplugin.meslekplugin.listeners;

import com.yourplugin.meslekplugin.Main;
import com.yourplugin.meslekplugin.managers.*;
import com.yourplugin.meslekplugin.tasks.BandageTask;
import com.yourplugin.meslekplugin.tasks.RobberyTask;
import com.yourplugin.meslekplugin.tasks.TrashCollectionTask;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerInteractListener implements Listener {

    private final Main plugin;
    private final JobManager jobManager;
    private final ItemManager itemManager;
    private final LocationManager locationManager;
    private final EconomyManager economyManager;
    private final CooldownManager cooldownManager;

    private final Map<UUID, Boolean> canBeHandcuffed = new HashMap<>();
    private final Map<UUID, Integer> robberyMoney = new HashMap<>();
    private final Map<UUID, Boolean> isRobbing = new HashMap<>();
    private final Map<UUID, Boolean> isCollectingTrash = new HashMap<>();

    public PlayerInteractListener(Main plugin) {
        this.plugin = plugin;
        this.jobManager = plugin.getJobManager();
        this.itemManager = plugin.getItemManager();
        this.locationManager = plugin.getLocationManager();
        this.economyManager = plugin.getEconomyManager();
        this.cooldownManager = plugin.getCooldownManager();
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (item == null) return;

        Action action = event.getAction();
        Block clickedBlock = event.getClickedBlock();

        // === DOKTOR - BANDAJ KULLANIMI (SADECE BAŞKA OYUNCUYA) ===
        if (action == Action.RIGHT_CLICK_BLOCK || action == Action.RIGHT_CLICK_AIR) {
            if (itemManager.isBandageItem(item) && jobManager.hasJob(player, "Doktor")) {
                event.setCancelled(true);

                // Sağ tıkla başka oyuncuya tedavi
                Player target = getTargetPlayer(player);
                if (target == null || target.equals(player)) {
                    player.sendMessage(ChatColor.RED + "Bandajı sadece başka oyuncuya uygulayabilirsin!");
                    return;
                }

                JobListener jobListener = new JobListener(plugin);
                if (!jobListener.hasBrokenLeg(target)) {
                    player.sendMessage(ChatColor.RED + target.getName() + " oyuncusunun ayağı kırık değil!");
                    return;
                }

                if (cooldownManager.isOnBandageCooldown(player)) {
                    player.sendMessage(ChatColor.RED + "Bandaj cooldown'ı aktif! Bekle.");
                    return;
                }

                cooldownManager.setBandageCooldown(player);
                item.setAmount(item.getAmount() - 1);

                player.sendMessage(ChatColor.GREEN + target.getName() + " oyuncusuna bandaj uygulanıyor...");
                target.sendMessage(ChatColor.GREEN + "Doktor " + player.getName() + " sana tedavi uyguluyor...");

                new BandageTask(plugin, player, target).runTaskLater(plugin, 100L); // 5 saniye
                return;
            }
        }

        // === HACKER - BANK / ATM SOYGUNU ===
        if (clickedBlock != null && action == Action.RIGHT_CLICK_BLOCK) {
            Location loc = clickedBlock.getLocation();

            if ((locationManager.isATM(loc) || locationManager.isBank(loc)) && jobManager.hasJob(player, "Hacker")) {
                if (!itemManager.isTabletItem(item)) {
                    player.sendMessage(ChatColor.RED + "Banka/ATM soymak için Hacker Tableti kullanmalısın!");
                    return;
                }

                if (locationManager.isOnCooldown(loc)) {
                    player.sendMessage(ChatColor.RED + "Bu yer soyuldu! " + locationManager.getCooldownLeft(loc) + " saniye bekle.");
                    return;
                }

                if (cooldownManager.isOnRobberyCooldown(player)) {
                    player.sendMessage(ChatColor.RED + "Soygun cooldown'ındasın!");
                    return;
                }

                event.setCancelled(true);
                String type = locationManager.isBank(loc) ? "bank" : "atm";
                locationManager.setCooldown(loc, plugin.getConfig().getInt("cooldowns.robbery_location", 120), type);
                cooldownManager.setRobberyCooldown(player);

                player.sendMessage(ChatColor.DARK_RED + "Soygun başladı! Hareket etme...");
                new RobberyTask(plugin, player, this).runTaskTimer(plugin, 0L, 20L);
                isRobbing.put(player.getUniqueId(), true);
                return;
            }

            // === ÇÖPÇÜ - ÇÖP TOPLAMA ===
            if (locationManager.isTrashCan(loc) && jobManager.hasJob(player, "Çöpçü")) {
                if (isCollectingTrash.getOrDefault(player.getUniqueId(), false)) return;

                if (locationManager.isOnCooldown(loc)) {
                    player.sendMessage(ChatColor.RED + "Bu çöp kutusu alındı! " + locationManager.getCooldownLeft(loc) + " saniye bekle.");
                    return;
                }

                event.setCancelled(true);
                locationManager.setCooldown(loc, plugin.getConfig().getInt("cooldowns.trash_location", 120), "trash");
                startTrashCollection(player);
                return;
            }
        }
    }

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Player)) return;

        Player police = event.getPlayer();
        Player criminal = (Player) event.getRightClicked();

        if (!jobManager.hasJob(police, "Polis")) return;
        if (!itemManager.isHandcuffItem(police.getInventory().getItemInMainHand())) return;
        if (!canBeHandcuffed.getOrDefault(criminal.getUniqueId(), false)) {
            police.sendMessage(ChatColor.RED + "Bu oyuncu henüz kelepçelenemez!");
            return;
        }

        event.setCancelled(true);
        arrestPlayer(police, criminal);
    }

    private void arrestPlayer(Player police, Player criminal) {
        int stolen = robberyMoney.getOrDefault(criminal.getUniqueId(), 0);
        if (stolen > 0) economyManager.withdrawPlayer(criminal, stolen);

        int reward = plugin.getConfig().getInt("jobs.police.reward", 450);
        economyManager.depositPlayer(police, reward);

        Location jail = locationManager.getJailLocation();
        if (jail == null) {
            police.sendMessage(ChatColor.RED + "Hapishane ayarlanmamış!");
            return;
        }

        criminal.teleport(jail);
        plugin.getJailedPlayers().add(criminal.getUniqueId());

        police.sendMessage(ChatColor.GREEN + criminal.getName() + " tutuklandı! +" + reward + " TL");
        criminal.sendMessage(ChatColor.RED + "Tutuklandın! Hapistesin.");

        int time = plugin.getConfig().getInt("jobs.police.jail-duration", 300) * 20;
        new BukkitRunnable() {
            @Override
            public void run() {
                if (criminal.isOnline()) {
                    criminal.teleport(criminal.getWorld().getSpawnLocation());
                    criminal.sendMessage(ChatColor.GREEN + "Hapis cezan bitti!");
                }
                plugin.getJailedPlayers().remove(criminal.getUniqueId());
                canBeHandcuffed.remove(criminal.getUniqueId());
                robberyMoney.remove(criminal.getUniqueId());
            }
        }.runTaskLater(plugin, time);
    }

    private void startTrashCollection(Player player) {
        isCollectingTrash.put(player.getUniqueId(), true);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 120, 255));
        player.setVelocity(new Vector(0, 0, 0));
        player.sendTitle(ChatColor.GREEN + "Çöp toplanıyor...", ChatColor.YELLOW + "5 saniye", 10, 100, 10);
        new TrashCollectionTask(plugin, player, this).runTaskTimer(plugin, 0L, 20L);
    }

    // Yardımcı metod: Doktorun baktığı oyuncuyu alır
    private Player getTargetPlayer(Player doctor) {
        for (Player p : doctor.getWorld().getPlayers()) {
            if (p.equals(doctor)) continue;
            if (doctor.getLocation().distance(p.getLocation()) <= 3 && doctor.hasLineOfSight(p)) {
                return p;
            }
        }
        return null;
    }

    // Getter / Setter
    public void setCanBeHandcuffed(Player p, boolean v) { canBeHandcuffed.put(p.getUniqueId(), v); }
    public void setRobberyMoney(Player p, int m) { robberyMoney.put(p.getUniqueId(), m); }
    public void setRobbing(Player p, boolean v) { isRobbing.put(p.getUniqueId(), v); }
    public void setCollectingTrash(Player p, boolean v) { isCollectingTrash.put(p.getUniqueId(), v); }
    public boolean canBeHandcuffed(Player p) { return canBeHandcuffed.getOrDefault(p.getUniqueId(), false); }
}