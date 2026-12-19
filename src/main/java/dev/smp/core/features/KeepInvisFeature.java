package dev.smp.core.features;

import dev.smp.core.SMPCore;
import dev.smp.core.feature.ToggleFeature;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * /keepinvis &lt;players&gt; on|off gives permanent invisibility that comes back
 * after death and can't be removed by drinking milk or popping a totem.
 */
public final class KeepInvisFeature extends ToggleFeature {

    public KeepInvisFeature(SMPCore plugin) {
        super(plugin, "keepinvis", true);
    }

    @Override
    protected void apply(Player player, boolean isMarked) {
        if (isMarked) {
            // infinite, no particles, icon shown so the player knows
            player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY,
                    PotionEffect.INFINITE_DURATION, 0, false, false, true));
        } else {
            PotionEffect current = player.getPotionEffect(PotionEffectType.INVISIBILITY);
            // only remove our infinite effect, not a normal invisibility potion
            if (current != null && current.isInfinite()) {
                player.removePotionEffect(PotionEffectType.INVISIBILITY);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEffectRemoved(EntityPotionEffectEvent event) {
        if (!(event.getEntity() instanceof Player player) || !isMarked(player)) return;
        if (event.getModifiedType() != PotionEffectType.INVISIBILITY) return;
        boolean removing = event.getAction() == EntityPotionEffectEvent.Action.REMOVED
                || event.getAction() == EntityPotionEffectEvent.Action.CLEARED;
        boolean blockedCause = event.getCause() == EntityPotionEffectEvent.Cause.MILK
                || event.getCause() == EntityPotionEffectEvent.Cause.TOTEM;
        if (removing && blockedCause) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (isMarked(player)) {
            // effects can't be added until the player has fully respawned
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (player.isOnline() && isMarked(player)) apply(player, true);
            });
        }
    }
}
