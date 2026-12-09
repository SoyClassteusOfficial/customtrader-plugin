package com.example.customtrader;

import org.bukkit.Material;
import org.bukkit.potion.PotionEffectType;

import java.util.Map;

/**
 * Una oferta del aldeano: que item vende, cuanto cuesta y (opcional) que
 * efecto de pocion infinito da mientras lo llevas puesto.
 */
public class TradeOffer {

    public final String name;
    public final String colorName;
    public final Material material;
    public final int amount;
    /** clave de minecraft (ej. "protection") -> nivel */
    public final Map<String, Integer> enchantments;
    /** null si la oferta no da ningun efecto */
    public final PotionEffectType effectType;
    /** null si la oferta no da ningun efecto */
    public final String effectKeyValue;
    public final int amplifier;
    public final Material currency;
    public final int price;
    public final int maxUses;

    public TradeOffer(String name, String colorName, Material material, int amount,
                      Map<String, Integer> enchantments,
                      PotionEffectType effectType, String effectKeyValue, int amplifier,
                      Material currency, int price, int maxUses) {
        this.name = name;
        this.colorName = colorName;
        this.material = material;
        this.amount = amount;
        this.enchantments = enchantments;
        this.effectType = effectType;
        this.effectKeyValue = effectKeyValue;
        this.amplifier = amplifier;
        this.currency = currency;
        this.price = price;
        this.maxUses = maxUses;
    }
}
