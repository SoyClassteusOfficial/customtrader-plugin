package com.example.customtrader;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * LIMITACION A TENER EN CUENTA:
 * Esto controla el efecto por TIPO (resistencia, fuerza, etc.), no por pieza
 * especifica. Si un jugador tiene Resistencia por otra via (una pocion normal,
 * una baliza) y se saca la armadura a la vez, esa otra fuente tambien se corta,
 * porque no se diferencia el origen del efecto. Es la misma limitacion que
 * tenia la version en datapack.
 */
public class ArmorEffectManager {

    private final CustomTraderPlugin plugin;
    private final NamespacedKey effectKey;

    public ArmorEffectManager(CustomTraderPlugin plugin, NamespacedKey effectKey) {
        this.plugin = plugin;
        this.effectKey = effectKey;
    }

    public void tick() {
        Map<String, TradeOffer> offersByKey = plugin.getOffersByEffectKey();
        Set<PotionEffectType> managedTypes = plugin.getManagedEffectTypes();
        if (offersByKey.isEmpty()) return;

        for (Player player : Bukkit.getOnlinePlayers()) {
            Set<PotionEffectType> active = new HashSet<>();

            ItemStack[] slots = {
                    player.getInventory().getHelmet(),
                    player.getInventory().getChestplate(),
                    player.getInventory().getLeggings(),
                    player.getInventory().getBoots()
            };

            for (ItemStack item : slots) {
                TradeOffer offer = readOffer(item, offersByKey);
                if (offer == null) continue;

                active.add(offer.effectType);
                player.addPotionEffect(new PotionEffect(
                        offer.effectType,
                        PotionEffect.INFINITE_DURATION,
                        offer.amplifier,
                        false,  // ambient
                        true,   // particulas
                        true    // icono (el simbolo infinito en pantalla)
                ));
            }

            // Lo que ya no esta activo por ninguna pieza puesta, se quita.
            for (PotionEffectType type : managedTypes) {
                if (!active.contains(type) && player.hasPotionEffect(type)) {
                    player.removePotionEffect(type);
                }
            }
        }
    }

    private TradeOffer readOffer(ItemStack item, Map<String, TradeOffer> offersByKey) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        String key = meta.getPersistentDataContainer().get(effectKey, PersistentDataType.STRING);
        if (key == null) return null;
        return offersByKey.get(key);
    }
}
