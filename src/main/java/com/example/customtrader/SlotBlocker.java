package com.example.customtrader;

import com.example.customtrader.gui.Gui;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.Set;

/**
 * Bloquea slots del inventario para los items "con costo" (EffectMode.COST).
 *
 * Un slot bloqueado tiene un bloque de Barrera con una marca invisible
 * (ct_barrier). Si habia algo en el slot, se tira al piso antes de ponerla. Cuando
 * el jugador deja de llevar el item, las barreras se sacan y los slots quedan
 * vacios (lo que se tiro no se devuelve).
 *
 * Esta clase tambien evita que las barreras se puedan mover, tirar, colocar o
 * dejar caer al morir: son solo un "candado" visual, nunca un item real.
 */
public class SlotBlocker implements Listener {

    private final CustomTraderPlugin plugin;

    public SlotBlocker(CustomTraderPlugin plugin) {
        this.plugin = plugin;
    }

    // ------------------------------------------------------------------
    // Poner y sacar las barreras
    // ------------------------------------------------------------------

    /**
     * Deja bloqueados exactamente "wanted" slots del inventario (0-35). Empieza por el
     * ultimo (35) hacia atras y se salta los de "keep" (donde estan los items con
     * costo, que nunca se pisan). Con wanted = 0 se sacan todas las barreras.
     */
    public void sync(Player player, int wanted, Set<Integer> keep) {
        PlayerInventory inv = player.getInventory();

        boolean[] target = new boolean[36];
        int left = wanted;
        for (int slot = 35; slot >= 0 && left > 0; slot--) {
            if (keep.contains(slot)) continue;
            target[slot] = true;
            left--;
        }

        boolean dropped = false;
        for (int slot = 0; slot < 36; slot++) {
            ItemStack current = inv.getItem(slot);
            boolean barrier = isBarrier(current);

            if (target[slot]) {
                if (barrier) continue;
                if (current != null && !current.getType().isAir()) {
                    drop(player, current.clone());
                    dropped = true;
                }
                inv.setItem(slot, createBarrier());
            } else if (barrier) {
                inv.setItem(slot, null);
            }
        }

        if (dropped) {
            player.sendMessage(Gui.LEGACY.deserialize(
                    "&6[CustomTrader] &cTu item ocupa slots del inventario: lo que había ahí se soltó al piso."));
        }
    }

    /** Saca todas las barreras del inventario de un jugador. */
    public void clear(Player player) {
        PlayerInventory inv = player.getInventory();
        for (int slot = 0; slot < 36; slot++) {
            if (isBarrier(inv.getItem(slot))) inv.setItem(slot, null);
        }
    }

    /** Saca las barreras de todos los jugadores (al apagar el plugin). */
    public void clearAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            clear(player);
        }
    }

    private void drop(Player player, ItemStack item) {
        Item entity = player.getWorld().dropItemNaturally(player.getLocation(), item);
        entity.setPickupDelay(40); // 2 segundos, para que se vea que cae y no vuelva solo al inventario
    }

    private ItemStack createBarrier() {
        ItemStack item = new ItemStack(Material.BARRIER);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Gui.text("&c&lSlot bloqueado"));
        meta.lore(List.of(
                Gui.text("&7Lo ocupa un item con costo."),
                Gui.text("&7Se libera al dejar de llevarlo.")));
        meta.getPersistentDataContainer().set(plugin.getBarrierKey(), PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return item;
    }

    /** Dice si el item es una de las barreras del plugin (y no una Barrera cualquiera). */
    public boolean isBarrier(ItemStack item) {
        if (item == null || item.getType() != Material.BARRIER || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(plugin.getBarrierKey(), PersistentDataType.BYTE);
    }

    // ------------------------------------------------------------------
    // Que no se puedan mover, tirar ni colocar
    // ------------------------------------------------------------------

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (isBarrier(event.getCurrentItem()) || isBarrier(event.getCursor())) {
            event.setCancelled(true);
            return;
        }
        // teclas 1-9: cambian el item del slot por el de esa casilla de la barra rapida
        if (event.getClick() == ClickType.NUMBER_KEY) {
            int button = event.getHotbarButton();
            if (button >= 0 && isBarrier(event.getWhoClicked().getInventory().getItem(button))) {
                event.setCancelled(true);
            }
        }
    }

    /** En creativo los clics llegan por otro evento. */
    @EventHandler
    public void onCreative(InventoryCreativeEvent event) {
        if (isBarrier(event.getCurrentItem()) || isBarrier(event.getCursor())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (isBarrier(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        if (isBarrier(event.getMainHandItem()) || isBarrier(event.getOffHandItem())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if (isBarrier(event.getItemInHand())) {
            event.setCancelled(true);
        }
    }

    /** Si el jugador muere, las barreras no se dropean (serian bloques de Barrera reales). */
    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        event.getDrops().removeIf(this::isBarrier);
    }

    /** Red de seguridad: ninguna barrera del plugin puede existir como item en el suelo. */
    @EventHandler
    public void onItemSpawn(ItemSpawnEvent event) {
        if (isBarrier(event.getEntity().getItemStack())) {
            event.setCancelled(true);
        }
    }

    /** Al salir se sacan, para que no queden guardadas en los datos del jugador. */
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        clear(event.getPlayer());
    }
}
