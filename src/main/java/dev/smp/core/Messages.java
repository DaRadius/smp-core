package dev.smp.core;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Player-facing text, loaded from messages.yml and written in MiniMessage format.
 * Keys missing from the server's copy fall back to the defaults inside the jar,
 * so new messages work straight away after an update.
 */
public final class Messages {

    private static final MiniMessage MINI = MiniMessage.miniMessage();

    private final SMPCore plugin;
    private YamlConfiguration messages;

    public Messages(SMPCore plugin) {
        this.plugin = plugin;
    }

    public void load() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        messages = YamlConfiguration.loadConfiguration(file);
        var stream = plugin.getResource("messages.yml");
        if (stream != null) {
            messages.setDefaults(YamlConfiguration.loadConfiguration(
                    new InputStreamReader(stream, StandardCharsets.UTF_8)));
        }
    }

    /**
     * Builds a message. Placeholders are given as pairs: "player", "Steve", "state", "on".
     * Values are inserted as plain text, so player names can't inject formatting.
     */
    public Component get(String key, String... placeholders) {
        // getString(key) checks the server's file first, then the jar's defaults.
        // (getString(key, fallback) would skip the defaults, so new keys would show as missing.)
        String raw = messages.getString(key);
        if (raw == null) {
            raw = "<red>Missing message: " + key;
        }
        String prefix = messages.getString("prefix");
        List<TagResolver> resolvers = new ArrayList<>();
        resolvers.add(Placeholder.parsed("prefix", prefix != null ? prefix : ""));
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            resolvers.add(Placeholder.unparsed(placeholders[i], placeholders[i + 1]));
        }
        return MINI.deserialize(raw, TagResolver.resolver(resolvers));
    }

    public void send(CommandSender to, String key, String... placeholders) {
        to.sendMessage(get(key, placeholders));
    }
}
