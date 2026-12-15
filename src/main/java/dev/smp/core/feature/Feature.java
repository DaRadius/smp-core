package dev.smp.core.feature;

import dev.smp.core.SMPCore;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

/**
 * One switchable part of the plugin. Each feature has a key that matches its
 * on/off switch under "features:" in config.yml.
 *
 * While a feature is on, its event listener is registered. When it is switched
 * off (or the plugin reloads) the listener is removed and {@link #onDisable()} runs.
 */
public abstract class Feature implements Listener {

    protected final SMPCore plugin;
    private final String key;
    private boolean enabled;

    protected Feature(SMPCore plugin, String key) {
        this.plugin = plugin;
        this.key = key;
    }

    public final String key() {
        return key;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    final void enable() {
        if (enabled) return;
        enabled = true;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        onEnable();
    }

    final void disable() {
        if (!enabled) return;
        enabled = false;
        HandlerList.unregisterAll(this);
        onDisable();
    }

    /** Runs when the feature is switched on, including at server start. */
    protected void onEnable() {
    }

    /** Runs when the feature is switched off, including at server stop. */
    protected void onDisable() {
    }
}
