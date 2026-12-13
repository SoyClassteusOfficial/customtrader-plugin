package com.example.customtrader;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Da y quita los efectos infinitos segun lo que lleva cada jugador (se revisa
 * cada segundo). Cuando esta activo el efecto de un item depende de su
 * EffectMode: armadura puesta, pasivo, empunado o pasivo con costo. Los items
 * "con costo" ademas le piden a SlotBlocker que bloquee slots del inventario.
 *
 * LIMITACION A TENER EN CUENTA:
 * Esto controla el efecto por TIPO (resistencia, fuerza, etc.), no por item
 * especifico. Si un jugador tiene Resistencia por otra via (una pocion normal,
 * una baliza) y se saca o suelta el item que la daba a la vez, esa otra fuente
 * tambien se corta, porque no se diferencia el origen del efecto.
 */
public class ItemEffectManager {

    /** Lo que se encontro al revisar el inventario de un jugador. */
    private static final class Scan {
        /** efecto -> amplificador mas alto entre los items que lo activan */
        final Map<PotionEffectType, Integer> active = new HashMap<>();
        /** cuantos slots hay que bloquear en total (suma de los items con costo activos) */
        int blocked = 0;
        /** slots del inventario (0-35) donde hay un item con costo: esos nunca se bloquean */
        final Set<Integer> costSlots = new HashSet<>();
    }

    private final CustomTraderPlugin plugin;
    private final SlotBlocker blocker;

    public ItemEffectManager(CustomTraderPlugin plugin, SlotBlocker blocker) {
        this.plugin = plugin;
        this.blocker = blocker;
    }

    public void tick() {
        Set<PotionEffectType> managedTypes = plugin.getManagedEffectTypes();

        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerInventory inv = player.getInventory();
            Scan scan = new Scan();

            // armadura: los 4 slots
            readEffect(inv.getHelmet(), EffectMode.Place.ARMOR, -1, scan);
            readEffect(inv.getChestplate(), EffectMode.Place.ARMOR, -1, scan);
            readEffect(inv.getLeggings(), EffectMode.Place.ARMOR, -1, scan);
            readEffect(inv.getBoots(), EffectMode.Place.ARMOR, -1, scan);

            // barra rapida (slots 0-8) y resto del inventario (9-35)
            for (int slot = 0; slot < 36; slot++) {
                EffectMode.Place place = slot < 9 ? EffectMode.Place.HOTBAR : EffectMode.Place.BAG;
                readEffect(inv.getItem(slot), place, slot, scan);
            }

            // mano secundaria
            readEffect(inv.getItemInOffHand(), EffectMode.Place.OFFHAND, -1, scan);

            for (Map.Entry<PotionEffectType, Integer> entry : scan.active.entrySet()) {
                player.addPotionEffect(new PotionEffect(
                        entry.getKey(),
                        PotionEffect.INFINITE_DURATION,
                        entry.getValue(),
                        false,  // ambient
                        true,   // particulas
                        true    // icono (el simbolo infinito en pantalla)
                ));
            }

            // Lo que ya no esta activo por ningun item, se quita.
            for (PotionEffectType type : managedTypes) {
                if (!scan.active.containsKey(type) && player.hasPotionEffect(type)) {
                    player.removePotionEffect(type);
                }
            }

            // Slots bloqueados por los items con costo (0 = se liberan todos).
            blocker.sync(player, scan.blocked, scan.costSlots);
        }
    }

    /**
     * Mira un item. Si tiene la marca del efecto y su modo lo activa en ese lugar,
     * lo suma a lo activo; si ademas es un item con costo, suma los slots que bloquea.
     * "slot" es el numero de slot del inventario (0-35), o -1 si no esta ahi.
     */
    private void readEffect(ItemStack item, EffectMode.Place place, int slot, Scan scan) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return;
        ItemMeta meta = item.getItemMeta();

        String effectName = meta.getPersistentDataContainer().get(plugin.getEffectKey(), PersistentDataType.STRING);
        if (effectName == null) return;

        // los items sin marca de modo (anteriores a la 1.3) se comportan como armadura
        EffectMode mode = EffectMode.fromKey(
                meta.getPersistentDataContainer().get(plugin.getModeKey(), PersistentDataType.STRING));
        if (!mode.activeIn(place)) return;

        PotionEffectType type = Registry.POTION_EFFECT_TYPE.get(NamespacedKey.minecraft(effectName));
        if (type == null) return;

        Integer amp = meta.getPersistentDataContainer().get(plugin.getAmpKey(), PersistentDataType.INTEGER);
        if (amp == null) amp = plugin.getLegacyAmplifier(effectName); // items de la v1.0.0

        scan.active.merge(type, amp, Math::max);

        if (mode == EffectMode.COST) {
            Integer slots = meta.getPersistentDataContainer().get(plugin.getSlotsKey(), PersistentDataType.INTEGER);
            scan.blocked += Math.max(1, slots != null ? slots : 1);
            if (slot >= 0) scan.costSlots.add(slot);
        }
    }
}
