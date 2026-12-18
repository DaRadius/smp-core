package dev.smp.core.features;

import dev.smp.core.SMPCore;
import dev.smp.core.feature.ToggleFeature;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;

/** /break &lt;players&gt; off stops players breaking blocks, scooping liquids and breaking paintings or item frames. */
public final class BreakFeature extends ToggleFeature {

    public BreakFeature(SMPCore plugin) {
        super(plugin, "break", false);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        block(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBucket(PlayerBucketFillEvent event) {
        block(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHanging(HangingBreakByEntityEvent event) {
        if (event.getRemover() instanceof Player player) block(player, event);
    }

    private void block(Player player, Cancellable event) {
        if (isMarked(player)) {
            event.setCancelled(true);
            player.sendActionBar(plugin.messages().get("break.blocked"));
        }
    }
}
