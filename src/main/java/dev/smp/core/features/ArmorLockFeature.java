package dev.smp.core.features;

import dev.smp.core.SMPCore;
import dev.smp.core.feature.ToggleFeature;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockDispenseArmorEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

/**
 * /armorlock &lt;players&gt; on|off stops players taking off or swapping their
 * armour, so costumes stay on during a scene.
 */
public final class ArmorLockFeature extends ToggleFeature {

    /** Raw slot numbers of the armour slots in the player's own inventory screen. */
    private static final Set<Integer> ARMOR_RAW_SLOTS = Set.of(5, 6, 7, 8);

    public ArmorLockFeature(SMPCore plugin) {
        super(plugin, "armorlock", true);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player) || !isMarked(player)) return;

        boolean armorSlot = event.getSlotType() == InventoryType.SlotType.ARMOR;
        boolean shiftEquip = event.isShiftClick() && isArmor(event.getCurrentItem());
        if (armorSlot || shiftEquip) {
            event.setCancelled(true);
            player.sendActionBar(plugin.messages().get("armorlock.blocked"));
            // resync so the client doesn't show the item as moved
            plugin.getServer().getScheduler().runTask(plugin, player::updateInventory);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player) || !isMarked(player)) return;
        if (event.getView().getTopInventory().getType() != InventoryType.CRAFTING) return;
        for (int slot : event.getRawSlots()) {
            if (ARMOR_RAW_SLOTS.contains(slot)) {
                event.setCancelled(true);
                returnDraggedItems(player, event.getOldCursor().clone());
                return;
            }
        }
    }

    /**
     * A cancelled drag should put the items back on the cursor, but the client
     * (especially in creative) can lose track of them. Next tick, if the cursor
     * is empty, give the items back to the inventory, then resync the client.
     */
    private void returnDraggedItems(Player player, ItemStack dragged) {
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) return;
            if (player.getItemOnCursor().getType().isAir()) {
                player.getInventory().addItem(dragged).values()
                        .forEach(left -> player.getWorld().dropItem(player.getLocation(), left));
            }
            player.updateInventory();
        });
    }

    /** Right-clicking armour in hand swaps it with what's worn; block that too. */
    @EventHandler(priority = EventPriority.LOW)
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (!isMarked(event.getPlayer()) || !isArmor(event.getItem())) return;
        event.setUseItemInHand(Event.Result.DENY);
        event.getPlayer().sendActionBar(plugin.messages().get("armorlock.blocked"));
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDispense(BlockDispenseArmorEvent event) {
        LivingEntity target = event.getTargetEntity();
        if (target instanceof Player player && isMarked(player)) {
            event.setCancelled(true);
        }
    }

    private static boolean isArmor(ItemStack item) {
        if (item == null || item.getType().isAir()) return false;
        EquipmentSlot slot = item.getType().getEquipmentSlot();
        return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST
                || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
    }
}
