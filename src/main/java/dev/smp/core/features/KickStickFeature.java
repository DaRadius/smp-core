package dev.smp.core.features;

import dev.smp.core.SMPCore;
import dev.smp.core.feature.Feature;
import dev.smp.core.util.Targets;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * /kickstick [player] gives a stick. Hitting a player with it kicks them
 * with no "left the game" message, so they vanish cleanly from a scene.
 */
public final class KickStickFeature extends Feature implements TabExecutor {

    private static final String USE_PERMISSION = "smpcore.kickstick.use";

    private final NamespacedKey stickKey;
    /** Players being kicked by the stick, so their leave message can be hidden. */
    private final Set<UUID> silentKicks = new HashSet<>();
    /** When each player was last kicked by the stick, so a quick rejoin can be silent too. */
    private final Map<UUID, Long> kickedAt = new HashMap<>();

    public KickStickFeature(SMPCore plugin) {
        super(plugin, "kickstick");
        this.stickKey = new NamespacedKey(plugin, "kickstick");
    }

    private ItemStack createStick() {
        ItemStack stick = new ItemStack(Material.STICK);
        stick.editMeta(meta -> {
            meta.displayName(plugin.messages().get("kickstick.item-name"));
            meta.setEnchantmentGlintOverride(true);
            meta.getPersistentDataContainer().set(stickKey, PersistentDataType.BOOLEAN, true);
        });
        return stick;
    }

    private boolean isStick(ItemStack item) {
        return item != null && item.getType() == Material.STICK && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(stickKey);
    }

    // Fires on every attack attempt, even where PvP is off, so the stick works in any world.
    @EventHandler(priority = EventPriority.HIGH)
    public void onHit(PrePlayerAttackEntityEvent event) {
        Player hitter = event.getPlayer();
        if (!(event.getAttacked() instanceof Player victim)) return;
        if (!isStick(hitter.getInventory().getItemInMainHand()) || !hitter.hasPermission(USE_PERMISSION)) return;
        event.setCancelled(true);
        if (victim.equals(hitter)) return;
        silentKicks.add(victim.getUniqueId());
        kickedAt.put(victim.getUniqueId(), System.currentTimeMillis());
        victim.kick(plugin.messages().get("kickstick.kick-reason"));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onKick(PlayerKickEvent event) {
        if (silentKicks.contains(event.getPlayer().getUniqueId())) {
            event.leaveMessage(Component.empty());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onQuit(PlayerQuitEvent event) {
        if (silentKicks.remove(event.getPlayer().getUniqueId())) {
            event.quitMessage(null);
        }
    }

    /**
     * A player kicked by the stick who rejoins within the configured time
     * (kickstick.silent-rejoin-minutes, 0 = off) joins without a join message.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent event) {
        Long kicked = kickedAt.remove(event.getPlayer().getUniqueId());
        if (kicked == null) return;
        long windowMillis = plugin.getConfig().getLong("kickstick.silent-rejoin-minutes") * 60_000L;
        if (System.currentTimeMillis() - kicked <= windowMillis) {
            event.joinMessage(null);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        var msg = plugin.messages();
        if (!isEnabled()) {
            msg.send(sender, "core.feature-disabled");
            return true;
        }
        List<Player> targets;
        if (args.length >= 1) {
            targets = Targets.players(sender, args[0]);
            if (targets.isEmpty()) {
                msg.send(sender, "core.no-players", "target", args[0]);
                return true;
            }
        } else if (sender instanceof Player self) {
            targets = List.of(self);
        } else {
            msg.send(sender, "core.players-only");
            return true;
        }
        for (Player target : targets) {
            target.getInventory().addItem(createStick());
        }
        msg.send(sender, "kickstick.given", "players", Targets.describe(targets));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        return args.length == 1 ? Targets.suggestions(args[0]) : List.of();
    }
}
