package dev.smp.core;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class SMPCore extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("SMPCore " + getPluginMeta().getVersion() + " enabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(Component.text("SMPCore " + getPluginMeta().getVersion(), NamedTextColor.GREEN));
        return true;
    }
}
