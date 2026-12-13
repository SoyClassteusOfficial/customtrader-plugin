package com.example.customtrader.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Utilidades para construir items y textos del menu (codigos de color con &). */
public final class Gui {

    private Gui() {}

    public static final LegacyComponentSerializer LEGACY =
            LegacyComponentSerializer.builder().character('&').hexColors().build();

    /** Elemento de una lista de opciones: clave interna, nombre en espanol e icono. */
    public record Entry(String key, String label, Material icon) {}

    public static final List<Entry> PROFESSIONS = List.of(
            new Entry("ARMORER", "Armero", Material.BLAST_FURNACE),
            new Entry("BUTCHER", "Carnicero", Material.SMOKER),
            new Entry("CARTOGRAPHER", "Cartógrafo", Material.CARTOGRAPHY_TABLE),
            new Entry("CLERIC", "Clérigo", Material.BREWING_STAND),
            new Entry("FARMER", "Granjero", Material.COMPOSTER),
            new Entry("FISHERMAN", "Pescador", Material.BARREL),
            new Entry("FLETCHER", "Flechero", Material.FLETCHING_TABLE),
            new Entry("LEATHERWORKER", "Peletero", Material.CAULDRON),
            new Entry("LIBRARIAN", "Bibliotecario", Material.LECTERN),
            new Entry("MASON", "Albañil", Material.STONECUTTER),
            new Entry("SHEPHERD", "Pastor", Material.LOOM),
            new Entry("TOOLSMITH", "Herrero de herramientas", Material.SMITHING_TABLE),
            new Entry("WEAPONSMITH", "Herrero de armas", Material.GRINDSTONE));

    public static final List<Entry> EFFECTS = List.of(
            new Entry("speed", "Velocidad", Material.SUGAR),
            new Entry("haste", "Prisa", Material.GOLDEN_PICKAXE),
            new Entry("strength", "Fuerza", Material.BLAZE_POWDER),
            new Entry("jump_boost", "Salto mejorado", Material.RABBIT_FOOT),
            new Entry("regeneration", "Regeneración", Material.GHAST_TEAR),
            new Entry("resistance", "Resistencia", Material.IRON_CHESTPLATE),
            new Entry("fire_resistance", "Resistencia al fuego", Material.MAGMA_CREAM),
            new Entry("water_breathing", "Respiración acuática", Material.PUFFERFISH),
            new Entry("invisibility", "Invisibilidad", Material.FERMENTED_SPIDER_EYE),
            new Entry("night_vision", "Visión nocturna", Material.GOLDEN_CARROT),
            new Entry("health_boost", "Salud extra", Material.APPLE),
            new Entry("absorption", "Absorción", Material.GOLDEN_APPLE),
            new Entry("saturation", "Saturación", Material.COOKED_BEEF),
            new Entry("luck", "Suerte", Material.EMERALD),
            new Entry("slow_falling", "Caída lenta", Material.FEATHER),
            new Entry("conduit_power", "Poder del conducto", Material.HEART_OF_THE_SEA),
            new Entry("dolphins_grace", "Gracia del delfín", Material.PRISMARINE_SHARD),
            new Entry("hero_of_the_village", "Héroe de la aldea", Material.EMERALD_BLOCK));

    public static final List<Entry> COLORS = List.of(
            new Entry("white", "Blanco", Material.WHITE_CONCRETE),
            new Entry("gray", "Gris", Material.LIGHT_GRAY_CONCRETE),
            new Entry("dark_gray", "Gris oscuro", Material.GRAY_CONCRETE),
            new Entry("black", "Negro", Material.BLACK_CONCRETE),
            new Entry("red", "Rojo", Material.RED_CONCRETE),
            new Entry("dark_red", "Rojo oscuro", Material.RED_TERRACOTTA),
            new Entry("gold", "Dorado", Material.ORANGE_CONCRETE),
            new Entry("yellow", "Amarillo", Material.YELLOW_CONCRETE),
            new Entry("green", "Verde claro", Material.LIME_CONCRETE),
            new Entry("dark_green", "Verde oscuro", Material.GREEN_CONCRETE),
            new Entry("aqua", "Celeste", Material.LIGHT_BLUE_CONCRETE),
            new Entry("dark_aqua", "Turquesa", Material.CYAN_CONCRETE),
            new Entry("blue", "Azul", Material.LAPIS_BLOCK),
            new Entry("dark_blue", "Azul oscuro", Material.BLUE_CONCRETE),
            new Entry("light_purple", "Rosa", Material.MAGENTA_CONCRETE),
            new Entry("dark_purple", "Morado", Material.PURPLE_CONCRETE));

    /** Cuando esta activo el efecto de un item. La clave es EffectMode.key. */
    public static final List<Entry> MODES = List.of(
            new Entry("armor", "Puesto (armadura)", Material.DIAMOND_CHESTPLATE),
            new Entry("passive", "Pasivo", Material.CHEST),
            new Entry("held", "Empuñado", Material.IRON_SWORD),
            new Entry("cost", "Pasivo con costo", Material.BARRIER));

    /** Decoraciones del nombre. La clave es el nombre de TextDecoration en minusculas (y la de traders.yml). */
    public static final List<Entry> DECORATIONS = List.of(
            new Entry("bold", "Negrita", Material.BOOK),
            new Entry("italic", "Cursiva", Material.FEATHER),
            new Entry("underlined", "Subrayado", Material.STRING),
            new Entry("strikethrough", "Tachado", Material.SHEARS),
            new Entry("obfuscated", "Ofuscado (mágico)", Material.ENCHANTED_BOOK));

    private static final Map<String, String> ENCHANT_NAMES = Map.ofEntries(
            Map.entry("protection", "Protección"),
            Map.entry("fire_protection", "Protección contra fuego"),
            Map.entry("feather_falling", "Caída de pluma"),
            Map.entry("blast_protection", "Protección contra explosiones"),
            Map.entry("projectile_protection", "Protección contra proyectiles"),
            Map.entry("respiration", "Respiración"),
            Map.entry("aqua_affinity", "Afinidad acuática"),
            Map.entry("thorns", "Espinas"),
            Map.entry("depth_strider", "Agilidad acuática"),
            Map.entry("frost_walker", "Caminante de escarcha"),
            Map.entry("soul_speed", "Velocidad de las almas"),
            Map.entry("swift_sneak", "Sigilo rápido"),
            Map.entry("sharpness", "Filo"),
            Map.entry("smite", "Castigo"),
            Map.entry("bane_of_arthropods", "Perdición de los artrópodos"),
            Map.entry("knockback", "Retroceso"),
            Map.entry("fire_aspect", "Aspecto ígneo"),
            Map.entry("looting", "Botín"),
            Map.entry("sweeping_edge", "Filo barrido"),
            Map.entry("efficiency", "Eficiencia"),
            Map.entry("silk_touch", "Toque de seda"),
            Map.entry("unbreaking", "Irrompibilidad"),
            Map.entry("fortune", "Fortuna"),
            Map.entry("power", "Poder"),
            Map.entry("punch", "Impacto"),
            Map.entry("flame", "Llama"),
            Map.entry("infinity", "Infinidad"),
            Map.entry("luck_of_the_sea", "Suerte marina"),
            Map.entry("lure", "Atracción"),
            Map.entry("loyalty", "Lealtad"),
            Map.entry("impaling", "Empalamiento"),
            Map.entry("riptide", "Propulsión acuática"),
            Map.entry("channeling", "Conductividad"),
            Map.entry("multishot", "Multidisparo"),
            Map.entry("quick_charge", "Disparo rápido"),
            Map.entry("piercing", "Perforación"),
            Map.entry("mending", "Reparación"),
            Map.entry("density", "Densidad"),
            Map.entry("breach", "Brecha"),
            Map.entry("wind_burst", "Ráfaga de viento"),
            Map.entry("binding_curse", "Maldición del ligamiento"),
            Map.entry("vanishing_curse", "Maldición de desaparición"));

    // ------------------------------------------------------------------
    // Textos
    // ------------------------------------------------------------------

    /** Texto con codigos & -> Component sin cursiva (los items la ponen por defecto). */
    public static Component text(String s) {
        return LEGACY.deserialize(s == null ? "" : s).decoration(TextDecoration.ITALIC, false);
    }

    /** Quita los codigos de color (&a, &l, &#ff0000...) de un texto. */
    public static String strip(String s) {
        if (s == null) return "";
        return s.replaceAll("&#[0-9a-fA-F]{6}", "").replaceAll("&[0-9a-fk-orA-FK-OR]", "");
    }

    /** Recorta un texto (sin colores) a n caracteres. */
    public static String cut(String s, int n) {
        String plain = strip(s);
        return plain.length() <= n ? plain : plain.substring(0, Math.max(0, n - 1)) + "…";
    }

    public static String roman(int n) {
        String[] r = {"0", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return n >= 0 && n < r.length ? r[n] : String.valueOf(n);
    }

    /** "fire_resistance" -> "Fire resistance" */
    public static String pretty(String key) {
        if (key == null || key.isEmpty()) return "";
        String s = key.toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public static String enchantName(String key) {
        String name = ENCHANT_NAMES.get(key);
        return name != null ? name : pretty(key);
    }

    public static Entry find(List<Entry> list, String key) {
        if (key == null) return null;
        for (Entry e : list) {
            if (e.key().equalsIgnoreCase(key)) return e;
        }
        return null;
    }

    public static Material professionIcon(String key) {
        Entry e = find(PROFESSIONS, key);
        return e != null ? e.icon() : Material.VILLAGER_SPAWN_EGG;
    }

    public static String professionLabel(String key) {
        Entry e = find(PROFESSIONS, key);
        return e != null ? e.label() : pretty(key);
    }

    public static String effectLabel(String key) {
        Entry e = find(EFFECTS, key);
        if (e != null) return e.label();
        // efectos que no estan en la lista basica (se eligen con el buscador)
        String name = SearchDict.effectName(key);
        return name != null ? name : pretty(key);
    }

    public static String modeLabel(String key) {
        Entry e = find(MODES, key);
        return e != null ? e.label() : pretty(key);
    }

    public static String colorLabel(String key) {
        Entry e = find(COLORS, key);
        return e != null ? e.label() : pretty(key);
    }

    // ------------------------------------------------------------------
    // Items
    // ------------------------------------------------------------------

    public static ItemStack icon(Material material, String name, String... lore) {
        return icon(material, name, Arrays.asList(lore));
    }

    public static ItemStack icon(Material material, String name, List<String> lore) {
        Material m = (material == null || material.isAir() || !material.isItem()) ? Material.BARRIER : material;
        ItemStack item = new ItemStack(m);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(text(name));
        if (lore != null && !lore.isEmpty()) {
            List<Component> lines = new ArrayList<>();
            for (String line : lore) lines.add(text(line));
            meta.lore(lines);
        }
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        item.setItemMeta(meta);
        return item;
    }

    /** Reemplaza el lore de un item que ya existe (por ejemplo el item real de una oferta). */
    public static ItemStack withLore(ItemStack item, List<String> lore) {
        ItemMeta meta = item.getItemMeta();
        List<Component> lines = new ArrayList<>();
        for (String line : lore) lines.add(text(line));
        meta.lore(lines);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        item.setItemMeta(meta);
        return item;
    }
}
