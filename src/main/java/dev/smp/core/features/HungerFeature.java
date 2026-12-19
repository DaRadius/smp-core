package dev.smp.core.features;

import dev.smp.core.SMPCore;
import dev.smp.core.feature.ToggleFeature;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.FoodLevelChangeEvent;

/**
 * /hunger &lt;players&gt; off keeps players' food bar full.
 * /hunger &lt;players&gt; on lets it drain normally again.
 */
public final class HungerFeature extends ToggleFeature {

    private static final int FULL = 20;

    public HungerFeature(SMPCore plugin) {
        super(plugin, "hunger", false);
    }

    @Override
    protected void apply(Player player, boolean isMarked) {
        if (isMarked) player.setFoodLevel(FULL);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFoodChange(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player player
                && isMarked(player)
                && event.getFoodLevel() < player.getFoodLevel()) {
            event.setCancelled(true);
        }
    }
}
