package dev.smp.core.features;

import dev.smp.core.SMPCore;
import dev.smp.core.feature.ToggleFeature;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.potion.PotionEffectType;

/**
 * /forcehalfheart &lt;players&gt; on|off locks players at half a heart while all
 * their heart containers still show. Healing, regeneration and absorption are
 * blocked, so any hit kills them: useful for one-hit moments in scenes.
 * Turning it off heals them back to full.
 */
public final class ForceHalfHeartFeature extends ToggleFeature {

    private static final double HALF_HEART = 1.0;

    public ForceHalfHeartFeature(SMPCore plugin) {
        super(plugin, "forcehalfheart", true);
    }

    @Override
    protected void apply(Player player, boolean isMarked) {
        if (player.isDead()) return;
        if (isMarked) {
            player.setAbsorptionAmount(0);
            player.setHealth(Math.min(HALF_HEART, player.getHealth()));
        } else {
            AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
            if (maxHealth != null) player.setHealth(maxHealth.getValue());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHeal(EntityRegainHealthEvent event) {
        if (event.getEntity() instanceof Player player && isMarked(player)) {
            event.setCancelled(true);
        }
    }

    /** Golden apples give absorption hearts; block them so one hit still kills. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onAbsorption(EntityPotionEffectEvent event) {
        if (event.getEntity() instanceof Player player && isMarked(player)
                && event.getModifiedType() == PotionEffectType.ABSORPTION
                && event.getNewEffect() != null) {
            event.setCancelled(true);
        }
    }

    /** Players respawn on full health, so lock them again straight after. */
    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (isMarked(player)) {
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (player.isOnline() && isMarked(player)) apply(player, true);
            });
        }
    }
}
