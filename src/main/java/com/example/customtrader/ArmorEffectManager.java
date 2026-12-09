package com.example.customtrader;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * LIMITACION A TENER EN CUENTA:
 * Esto controla el efecto por TIPO (resistencia, fuerza, etc.), no por pieza
 * especifica. Si un jugador tiene Resistencia por otra via (una pocion normal,
 * una baliza) y se saca la armadura a la vez, esa otra fuente tambien se corta,
 * porque no se diferencia el origen del efecto.
 */
public class ArmorEffectManager {

    private final CustomTraderPlugin plugin;

    public ArmorEffectManager(CustomTraderPlugin plugin) {
        this.plugin = plugin;
    }

    public void tick() {
        Set<PotionEffectType> managedTypes = plugin.getManagedEffectTypes();
        if (managedTypes.isEmpty()) return;

        for (Player player : Bukkit.getOnlinePlayers()) {
            // efecto -> amplificador mas alto entre las piezas puestas
            Map<PotionEffectType, Integer> active = new HashMap<>();

            ItemStack[] slots = {
                    player.getInventory().getHelmet(),
                    player.getInventory().getChestplate(),
                    player.getInventory().getLeggings(),
                    player.getInventory().getBoots()
            };

            for (ItemStack item : slots) {
                readEffect(item, active);
            }

            for (Map.Entry<PotionEffectType, Integer> entry : active.entrySet()) {
                player.addPotionEffect(new PotionEffect(
                        entry.getKey(),
                        PotionEffect.INFINITE_DURATION,
                        entry.getValue(),
                        false,  // ambient
                        true,   // particulas
                        true    // icono (el simbolo infinito en pantalla)
                ));
            }

            // Lo que ya no esta activo por ninguna pieza puesta, se quita.
            for (PotionEffectType type : managedTypes) {
                if (!active.containsKey(type) && player.hasPotionEffect(type)) {
                    player.removePotionEffect(type);
                }
            }
        }
    }

    private void readEffect(ItemStack item, Map<PotionEffectType, Integer> active) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return;
        ItemMeta meta = item.getItemMeta();

        String effectName = meta.getPersistentDataContainer().get(plugin.getEffectKey(), PersistentDataType.STRING);
        if (effectName == null) return;

        PotionEffectType type = Registry.POTION_EFFECT_TYPE.get(NamespacedKey.minecraft(effectName));
        if (type == null) return;

        Integer amp = meta.getPersistentDataContainer().get(plugin.getAmpKey(), PersistentDataType.INTEGER);
        if (amp == null) amp = plugin.getLegacyAmplifier(effectName); // items de la v1.0.0

        active.merge(type, amp, Math::max);
    }
}
