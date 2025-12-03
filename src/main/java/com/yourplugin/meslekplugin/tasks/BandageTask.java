package com.yourplugin.meslekplugin.tasks;

import com.yourplugin.meslekplugin.Main;
import com.yourplugin.meslekplugin.listeners.JobListener;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class BandageTask extends BukkitRunnable {

    private final Main plugin;
    private final Player doctor;
    private final Player patient;

    public BandageTask(Main plugin, Player doctor, Player patient) {
        this.plugin = plugin;
        this.doctor = doctor;
        this.patient = patient;
    }

    @Override
    public void run() {
        JobListener listener = new JobListener(plugin);
        listener.healBrokenLeg(patient);
        doctor.sendMessage(ChatColor.GREEN + "Tedavi tamamlandı!");
        patient.sendMessage(ChatColor.GREEN + "Ayağınız iyileşti!");
    }
}