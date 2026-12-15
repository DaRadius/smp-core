package dev.smp.core.util;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Turns a command argument into online players. */
public final class Targets {

    private Targets() {
    }

    /**
     * Accepts a player name, a comma-separated list of names ("Steve,Alex"),
     * or a vanilla selector such as @a, @p or @a[distance=..10].
     * Returns an empty list if nothing matched.
     */
    public static List<Player> players(CommandSender sender, String arg) {
        Set<Player> found = new LinkedHashSet<>();
        if (arg.startsWith("@")) {
            try {
                for (Entity entity : Bukkit.selectEntities(sender, arg)) {
                    if (entity instanceof Player player) {
                        found.add(player);
                    }
                }
            } catch (IllegalArgumentException badSelector) {
                return List.of();
            }
        } else {
            for (String name : arg.split(",")) {
                Player player = Bukkit.getPlayerExact(name.trim());
                if (player != null) {
                    found.add(player);
                }
            }
        }
        return new ArrayList<>(found);
    }

    /** Suggestions for tab completion: online names plus the common selectors. */
    public static List<String> suggestions(String typed) {
        List<String> out = new ArrayList<>();
        for (String selector : List.of("@a", "@p", "@r", "@s")) {
            if (selector.startsWith(typed)) out.add(selector);
        }
        String lower = typed.toLowerCase();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getName().toLowerCase().startsWith(lower)) out.add(player.getName());
        }
        return out;
    }

    /** "Steve", "Steve and Alex", or "3 players", for messages. */
    public static String describe(List<Player> players) {
        return switch (players.size()) {
            case 1 -> players.getFirst().getName();
            case 2 -> players.get(0).getName() + " and " + players.get(1).getName();
            default -> players.size() + " players";
        };
    }
}
