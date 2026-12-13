package com.example.customtrader;

import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.potion.PotionEffectType;

import java.util.Map;
import java.util.Set;

/**
 * Una oferta del aldeano: que item vende, cuanto cuesta y (opcional) que
 * efecto de pocion infinito da, y cuando esta activo.
 */
public class TradeOffer {

    /** Maximo de slots que puede bloquear un item con costo (el inventario sin la barra rapida). */
    public static final int MAX_BLOCK_SLOTS = 27;

    public final String name;
    public final String colorName;
    /** decoraciones activadas del nombre: negrita, cursiva, subrayado, tachado, obfuscado */
    public final Set<TextDecoration> decorations;
    public final Material material;
    public final int amount;
    /** clave de minecraft (ej. "protection") -> nivel */
    public final Map<String, Integer> enchantments;
    /** null si la oferta no da ningun efecto */
    public final PotionEffectType effectType;
    /** null si la oferta no da ningun efecto */
    public final String effectKeyValue;
    public final int amplifier;
    /** cuando esta activo el efecto (solo importa si hay efecto) */
    public final EffectMode effectMode;
    /** cuantos slots del inventario bloquea con barreras (solo para EffectMode.COST) */
    public final int blockSlots;
    public final Material currency;
    public final int price;
    public final int maxUses;

    public TradeOffer(String name, String colorName, Set<TextDecoration> decorations,
                      Material material, int amount,
                      Map<String, Integer> enchantments,
                      PotionEffectType effectType, String effectKeyValue, int amplifier,
                      EffectMode effectMode, int blockSlots,
                      Material currency, int price, int maxUses) {
        this.name = name;
        this.colorName = colorName;
        this.decorations = decorations;
        this.material = material;
        this.amount = amount;
        this.enchantments = enchantments;
        this.effectType = effectType;
        this.effectKeyValue = effectKeyValue;
        this.amplifier = amplifier;
        this.effectMode = effectMode;
        this.blockSlots = blockSlots;
        this.currency = currency;
        this.price = price;
        this.maxUses = maxUses;
    }
}
