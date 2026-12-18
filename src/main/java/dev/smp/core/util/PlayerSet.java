package dev.smp.core.util;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * A saved set of players (by UUID), stored in a small YAML file so it
 * survives restarts and includes players who are offline.
 */
public final class PlayerSet {

    private final File file;
    private final Logger logger;
    private final Set<UUID> players = new LinkedHashSet<>();

    public PlayerSet(File file, Logger logger) {
        this.file = file;
        this.logger = logger;
        load();
    }

    public boolean contains(Player player) {
        return players.contains(player.getUniqueId());
    }

    /** Adds or removes a player. Returns true if anything changed. */
    public boolean set(Player player, boolean inSet) {
        boolean changed = inSet ? players.add(player.getUniqueId()) : players.remove(player.getUniqueId());
        if (changed) save();
        return changed;
    }

    public Set<UUID> all() {
        return Collections.unmodifiableSet(players);
    }

    private void load() {
        if (!file.exists()) return;
        for (String id : YamlConfiguration.loadConfiguration(file).getStringList("players")) {
            try {
                players.add(UUID.fromString(id));
            } catch (IllegalArgumentException ignored) {
                logger.warning("Skipping a bad UUID in " + file.getName() + ": " + id);
            }
        }
    }

    private void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("players", players.stream().map(UUID::toString).toList());
        try {
            file.getParentFile().mkdirs();
            yaml.save(file);
        } catch (IOException e) {
            logger.warning("Could not save " + file.getName() + ": " + e.getMessage());
        }
    }

    /** Convenience for features: the file lives at plugins/SMPCore/data/<name>.yml */
    public static PlayerSet inDataFolder(File dataFolder, String name, Logger logger) {
        return new PlayerSet(new File(new File(dataFolder, "data"), name + ".yml"), logger);
    }

    public static List<String> names(Set<UUID> ids) {
        return ids.stream()
                .map(id -> {
                    String name = Bukkit.getOfflinePlayer(id).getName();
                    return name != null ? name : id.toString();
                })
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }
}
