package dev.smp.core;

import dev.smp.core.command.SMPCoreCommand;
import dev.smp.core.feature.Feature;
import dev.smp.core.feature.FeatureManager;
import dev.smp.core.feature.ToggleFeature;
import dev.smp.core.features.ArmorLockFeature;
import dev.smp.core.features.BreakFeature;
import dev.smp.core.features.BuildFeature;
import dev.smp.core.features.ForceHalfHeartFeature;
import dev.smp.core.features.HalfHeartFeature;
import dev.smp.core.features.HungerFeature;
import dev.smp.core.features.KeepInvisFeature;
import dev.smp.core.features.KickStickFeature;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.java.JavaPlugin;

public final class SMPCore extends JavaPlugin {

    private Messages messages;
    private FeatureManager features;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        messages = new Messages(this);
        messages.load();

        features = new FeatureManager(this);
        registerFeatures();
        features.applyConfig();

        bind("smpcore", new SMPCoreCommand(this));

        getLogger().info("SMPCore " + getPluginMeta().getVersion() + " enabled.");
    }

    @Override
    public void onDisable() {
        if (features != null) {
            features.disableAll();
        }
    }

    /** Re-reads config.yml and messages.yml and switches features on or off to match. */
    public void reload() {
        reloadConfig();
        messages.load();
        features.applyConfig();
    }

    private void registerFeatures() {
        addToggle(new BuildFeature(this));
        addToggle(new BreakFeature(this));
        addToggle(new HalfHeartFeature(this));
        addToggle(new ForceHalfHeartFeature(this));
        addToggle(new HungerFeature(this));
        addToggle(new KeepInvisFeature(this));
        addToggle(new ArmorLockFeature(this));
        addFeature(new KickStickFeature(this));
    }

    /** Registers a feature that has its own command with the same name. */
    private <T extends Feature & TabExecutor> void addFeature(T feature) {
        features.register(feature);
        bind(feature.key(), feature);
    }

    /** Registers a per-player toggle feature and binds the command with the same name. */
    private void addToggle(ToggleFeature feature) {
        features.register(feature);
        bind(feature.key(), feature);
    }

    private void bind(String name, TabExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().warning("Command /" + name + " is missing from plugin.yml");
            return;
        }
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }

    public Messages messages() {
        return messages;
    }

    public FeatureManager features() {
        return features;
    }
}
