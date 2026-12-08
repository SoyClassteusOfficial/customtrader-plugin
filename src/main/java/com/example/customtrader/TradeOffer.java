package com.example.customtrader;

import org.bukkit.Material;
import org.bukkit.potion.PotionEffectType;

/**
 * Representa una sola oferta del aldeano: que pieza vende, de que color,
 * que encantamiento de defensa lleva y que efecto de pocion da al usarla.
 */
public class TradeOffer {

    public final String name;
    public final String colorName;
    public final Material material;
    public final int protectionLevel;
    public final PotionEffectType effectType;
    public final int amplifier;
    public final int priceEmeralds;
    public final int maxUses;
    public final String effectKeyValue;

    public TradeOffer(String name, String colorName, Material material, int protectionLevel,
                       PotionEffectType effectType, int amplifier, int priceEmeralds, int maxUses,
                       String effectKeyValue) {
        this.name = name;
        this.colorName = colorName;
        this.material = material;
        this.protectionLevel = protectionLevel;
        this.effectType = effectType;
        this.amplifier = amplifier;
        this.priceEmeralds = priceEmeralds;
        this.maxUses = maxUses;
        this.effectKeyValue = effectKeyValue;
    }
}
