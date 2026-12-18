package dev.smp.core.features;

import dev.smp.core.SMPCore;
import dev.smp.core.feature.ToggleFeature;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;

/** /build &lt;players&gt; off stops players placing blocks, liquids, paintings and item frames. */
public final class BuildFeature extends ToggleFeature {

    public BuildFeature(SMPCore plugin) {
        super(plugin, "build", false);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        block(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBucket(PlayerBucketEmptyEvent event) {
        block(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHanging(HangingPlaceEvent event) {
        if (event.getPlayer() != null) block(event.getPlayer(), event);
    }

    private void block(Player player, Cancellable event) {
        if (isMarked(player)) {
            event.setCancelled(true);
            player.sendActionBar(plugin.messages().get("build.blocked"));
        }
    }
}
