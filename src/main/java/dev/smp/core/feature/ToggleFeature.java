package dev.smp.core.feature;

import dev.smp.core.SMPCore;
import dev.smp.core.util.PlayerSet;
import dev.smp.core.util.Targets;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.List;

/**
 * A feature switched on or off per player with one command:
 * <pre>
 *   /&lt;command&gt; &lt;players&gt; on|off
 *   /&lt;command&gt; list
 * </pre>
 * The players it is "marked" for are saved to plugins/SMPCore/data/&lt;key&gt;.yml,
 * so it survives restarts and the list includes offline players.
 *
 * Some commands read naturally the other way round: "/build Steve off" should
 * stop Steve building. Those features pass {@code markedWhenOn = false}, so
 * "off" is what marks the player.
 */
public abstract class ToggleFeature extends Feature implements TabExecutor {

    private final boolean markedWhenOn;
    private final PlayerSet marked;

    protected ToggleFeature(SMPCore plugin, String key, boolean markedWhenOn) {
        super(plugin, key);
        this.markedWhenOn = markedWhenOn;
        this.marked = PlayerSet.inDataFolder(plugin.getDataFolder(), key, plugin.getLogger());
    }

    /** Whether the feature currently applies to this player. */
    protected final boolean isMarked(Player player) {
        return isEnabled() && marked.contains(player);
    }

    /**
     * Brings a player's state in line with whether they are marked, for features
     * that change something about the player (health, effects). Called on change,
     * on join, and for everyone online when the feature is switched on or off.
     */
    protected void apply(Player player, boolean isMarked) {
    }

    @Override
    protected void onEnable() {
        Bukkit.getOnlinePlayers().forEach(p -> apply(p, marked.contains(p)));
    }

    @Override
    protected void onDisable() {
        Bukkit.getOnlinePlayers().forEach(p -> {
            if (marked.contains(p)) apply(p, false);
        });
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (marked.contains(player)) apply(player, true);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        var msg = plugin.messages();
        if (!isEnabled()) {
            msg.send(sender, "core.feature-disabled");
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("list")) {
            var names = PlayerSet.names(marked.all());
            msg.send(sender, key() + ".list",
                    "count", String.valueOf(names.size()),
                    "players", names.isEmpty() ? "-" : String.join(", ", names));
            return true;
        }
        if (args.length != 2 || !(args[1].equalsIgnoreCase("on") || args[1].equalsIgnoreCase("off"))) {
            msg.send(sender, key() + ".usage", "label", label);
            return true;
        }
        List<Player> targets = Targets.players(sender, args[0]);
        if (targets.isEmpty()) {
            msg.send(sender, "core.no-players", "target", args[0]);
            return true;
        }
        boolean on = args[1].equalsIgnoreCase("on");
        boolean mark = on == markedWhenOn;
        for (Player target : targets) {
            if (marked.set(target, mark)) {
                apply(target, mark);
            }
        }
        msg.send(sender, key() + (on ? ".turned-on" : ".turned-off"),
                "players", Targets.describe(targets));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            var out = new java.util.ArrayList<>(Targets.suggestions(args[0]));
            if ("list".startsWith(args[0].toLowerCase())) out.add("list");
            return out;
        }
        if (args.length == 2 && !args[0].equalsIgnoreCase("list")) {
            return List.of("on", "off").stream().filter(s -> s.startsWith(args[1].toLowerCase())).toList();
        }
        return List.of();
    }
}
