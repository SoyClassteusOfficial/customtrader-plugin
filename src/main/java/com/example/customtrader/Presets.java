package com.example.customtrader;

import org.bukkit.Material;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Plantillas para crear aldeanos nuevos desde el menu sin escribir nada. */
public final class Presets {

    private Presets() {}

    public record Info(String key, String label, Material icon, String description) {}

    public static final List<Info> LIST = List.of(
            new Info("mago", "&d&lMago de armaduras", Material.DIAMOND_CHESTPLATE,
                    "4 armaduras de diamante con efecto infinito (resistencia, fuerza, regeneracion y velocidad)."),
            new Info("herrero", "&6&lHerrero de armas", Material.DIAMOND_SWORD,
                    "Espada, pico, arco y hacha encantados al maximo. Se pagan con diamantes."),
            new Info("tesorero", "&e&lMercader de tesoros", Material.TOTEM_OF_UNDYING,
                    "Manzanas doradas, totem, perlas, botellas de experiencia y mas."),
            new Info("vacio", "&f&lEn blanco", Material.PAPER,
                    "Un aldeano con una sola oferta de ejemplo para que armes lo tuyo desde cero."));

    /** Crea los datos (mapa listo para guardar en traders.yml) de un aldeano segun la plantilla. */
    public static Map<String, Object> create(String key, String displayName) {
        Map<String, Object> t = new LinkedHashMap<>();
        t.put("display-name", displayName);
        t.put("weight", 1);

        String profession = "ARMORER";
        List<Map<String, Object>> trades = new ArrayList<>();

        switch (key) {
            case "herrero" -> {
                profession = "WEAPONSMITH";
                trades.add(offer("Espada del Alba", "gold", "DIAMOND_SWORD", 1,
                        ench("sharpness", 5, "unbreaking", 3, "looting", 3), null, 0, "DIAMOND", 12, 3));
                trades.add(offer("Pico del Minero", "aqua", "DIAMOND_PICKAXE", 1,
                        ench("efficiency", 5, "unbreaking", 3, "fortune", 3), null, 0, "DIAMOND", 12, 3));
                trades.add(offer("Arco Certero", "green", "BOW", 1,
                        ench("power", 5, "unbreaking", 3, "infinity", 1), null, 0, "DIAMOND", 10, 3));
                trades.add(offer("Hacha Rompe-escudos", "red", "DIAMOND_AXE", 1,
                        ench("sharpness", 5, "efficiency", 5), null, 0, "DIAMOND", 10, 3));
            }
            case "tesorero" -> {
                profession = "LIBRARIAN";
                trades.add(offer("Manzanas Doradas", "gold", "GOLDEN_APPLE", 3,
                        ench(), null, 0, "EMERALD", 6, 10));
                trades.add(offer("Totem de la Inmortalidad", "yellow", "TOTEM_OF_UNDYING", 1,
                        ench(), null, 0, "EMERALD", 32, 3));
                trades.add(offer("Perlas del Fin", "dark_aqua", "ENDER_PEARL", 8,
                        ench(), null, 0, "EMERALD", 12, 5));
                trades.add(offer("Botellas de Experiencia", "green", "EXPERIENCE_BOTTLE", 16,
                        ench(), null, 0, "EMERALD", 16, 5));
                trades.add(offer("Manzana Encantada", "light_purple", "ENCHANTED_GOLDEN_APPLE", 1,
                        ench(), null, 0, "DIAMOND", 24, 2));
            }
            case "vacio" -> {
                profession = "ARMORER";
                trades.add(offer("Espada de ejemplo", "white", "DIAMOND_SWORD", 1,
                        ench("sharpness", 3), null, 0, "EMERALD", 8, 5));
            }
            default -> {
                profession = "ARMORER";
                trades.add(offer("Coraza de Resistencia", "aqua", "DIAMOND_CHESTPLATE", 1,
                        ench("protection", 4), "resistance", 1, "EMERALD", 32, 5));
                trades.add(offer("Grebas de Fuerza", "red", "DIAMOND_LEGGINGS", 1,
                        ench("protection", 4), "strength", 1, "EMERALD", 32, 5));
                trades.add(offer("Yelmo de Regeneracion", "light_purple", "DIAMOND_HELMET", 1,
                        ench("protection", 4), "regeneration", 0, "EMERALD", 24, 5));
                trades.add(offer("Botas Veloces", "yellow", "DIAMOND_BOOTS", 1,
                        ench("protection", 4), "speed", 1, "EMERALD", 24, 5));
            }
        }

        t.put("profession", profession);
        t.put("announce", "&d✦ &f¡El &d" + displayName + " &fha aparecido cerca del spawn!");
        t.put("despawn-announce", "&7" + displayName + " se ha marchado...");
        t.put("trades", trades);
        return t;
    }

    /** Oferta nueva con valores por defecto (para el boton "anadir oferta"). */
    public static Map<String, Object> blankOffer() {
        return offer("Oferta nueva", "white", "DIAMOND_SWORD", 1, ench(), null, 0, "EMERALD", 8, 5);
    }

    public static Map<String, Object> offer(String name, String color, String material, int amount,
                                            Map<String, Object> enchantments, String effect, int amplifier,
                                            String currency, int price, int maxUses) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("color", color);
        m.put("material", material);
        m.put("amount", amount);
        if (enchantments != null && !enchantments.isEmpty()) m.put("enchantments", enchantments);
        if (effect != null) {
            m.put("effect", effect);
            m.put("amplifier", amplifier);
        }
        m.put("currency", currency);
        m.put("price", price);
        m.put("max-uses", maxUses);
        return m;
    }

    private static Map<String, Object> ench(Object... keyValues) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            m.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
        }
        return m;
    }
}
