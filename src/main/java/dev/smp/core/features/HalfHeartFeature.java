package dev.smp.core.features;

import dev.smp.core.SMPCore;
import dev.smp.core.feature.ToggleFeature;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;

/**
 * /halfheart &lt;players&gt; on|off stops players' health dropping below half a
 * heart, so they can't be killed by accident. A hit that would kill them leaves
 * them on half a heart instead, still with the hurt flash and sound.
 *
 * /kill and the void still work, so a protected player can never get stuck.
 */
public final class HalfHeartFeature extends ToggleFeature {

    private static final double MIN_HEALTH = 1.0; // half a heart

    public HalfHeartFeature(SMPCore plugin) {
        super(plugin, "halfheart", true);
    }

    // HIGHEST so armour, enchantments and other plugins have already changed the damage.
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || !isMarked(player)) return;
        if (event.getCause() == DamageCause.KILL || event.getCause() == DamageCause.VOID) return;
        if (player.getHealth() - event.getFinalDamage() >= MIN_HEALTH) return;

        // Would drop below half a heart: cancel and leave them on exactly half a heart.
        event.setCancelled(true);
        if (player.getHealth() > MIN_HEALTH) {
            player.setHealth(MIN_HEALTH);
        }
        player.playHurtAnimation(0);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_HURT, 1f, 1f);
    }
}
