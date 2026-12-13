package com.example.customtrader.gui;

import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.potion.PotionEffectType;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Diccionario espanol -> ingles para el buscador de efectos y encantamientos.
 * El juego devuelve los nombres en ingles (Registry.POTION_EFFECT_TYPE y
 * Registry.ENCHANTMENT), asi que aca cada clave tiene su nombre en espanol y
 * algunos sinonimos. La busqueda no distingue mayusculas ni tildes ("proteccion"
 * encuentra "Protección") y tambien anda con los nombres en ingles ("strength",
 * "fire_resistance").
 */
public final class SearchDict {

    private SearchDict() {
    }

    /** Nombre en espanol de un efecto y sus sinonimos. */
    private record Names(String label, String[] aliases) {
    }

    /** Un resultado de la busqueda: que tan parecido es (0 = el mejor) y como se ordena. */
    private record Hit<T>(T item, int score, String label) {
    }

    /** Efectos que se aplican una sola vez: no sirven como efecto infinito, no se ofrecen. */
    private static final Set<String> NOT_INFINITE = Set.of("instant_health", "instant_damage");

    private static Map.Entry<String, Names> fx(String key, String label, String... aliases) {
        return Map.entry(key, new Names(label, aliases));
    }

    private static Map.Entry<String, String[]> enc(String key, String... aliases) {
        return Map.entry(key, aliases);
    }

    /** clave del efecto -> nombre en espanol y sinonimos */
    private static final Map<String, Names> EFFECTS = Map.ofEntries(
            fx("speed", "Velocidad", "rapidez", "rapido", "correr", "veloz"),
            fx("slowness", "Lentitud", "lento", "lenta", "ralentizar"),
            fx("haste", "Prisa", "minar rapido", "rapidez minera", "mineria rapida"),
            fx("mining_fatigue", "Fatiga de minería", "fatiga", "cansancio", "minar lento"),
            fx("strength", "Fuerza", "fuerte", "ataque", "mas dano"),
            fx("instant_health", "Salud instantánea", "curacion instantanea"),
            fx("instant_damage", "Daño instantáneo", "dano instantaneo"),
            fx("jump_boost", "Salto mejorado", "salto", "saltar", "super salto"),
            fx("nausea", "Náuseas", "nausea", "mareo", "mareos"),
            fx("regeneration", "Regeneración", "regenerar", "curar", "curacion", "vida"),
            fx("resistance", "Resistencia", "resistir", "defensa", "armadura", "reducir dano"),
            fx("fire_resistance", "Resistencia al fuego", "fuego", "inmunidad al fuego", "lava"),
            fx("water_breathing", "Respiración acuática", "respirar agua", "respirar bajo el agua", "agua", "bucear"),
            fx("invisibility", "Invisibilidad", "invisible"),
            fx("blindness", "Ceguera", "ciego"),
            fx("night_vision", "Visión nocturna", "ver de noche", "noche"),
            fx("hunger", "Hambre", "hambriento"),
            fx("weakness", "Debilidad", "debil"),
            fx("poison", "Veneno", "envenenado", "envenenamiento", "toxico"),
            fx("wither", "Wither", "marchitar", "marchitamiento", "descomposicion"),
            fx("health_boost", "Salud extra", "salud mejorada", "vida extra", "corazones", "mas vida"),
            fx("absorption", "Absorción", "absorber", "corazones dorados", "escudo"),
            fx("saturation", "Saturación", "saciedad", "comida"),
            fx("glowing", "Resplandor", "brillo", "brillar", "luminoso"),
            fx("levitation", "Levitación", "levitar", "flotar", "volar"),
            fx("luck", "Suerte", "buena suerte"),
            fx("unluck", "Mala suerte", "desgracia"),
            fx("slow_falling", "Caída lenta", "caida suave", "planear", "pluma", "paracaidas"),
            fx("conduit_power", "Poder del conducto", "conducto", "poder acuatico"),
            fx("dolphins_grace", "Gracia del delfín", "delfin", "nadar rapido", "nadar"),
            fx("bad_omen", "Mal presagio", "presagio", "incursion", "asalto"),
            fx("hero_of_the_village", "Héroe de la aldea", "heroe", "aldea", "aldeano", "descuento"),
            fx("darkness", "Oscuridad", "oscuro"),
            fx("trial_omen", "Presagio de prueba", "presagio", "prueba"),
            fx("raid_omen", "Presagio de asalto", "presagio", "incursion", "asalto"),
            fx("wind_charged", "Carga de viento", "viento", "cargado de viento"),
            fx("weaving", "Tejido", "telarana", "telaranas", "tejer"),
            fx("oozing", "Supuración", "baba", "limo", "slime"),
            fx("infested", "Infestación", "infestado", "plaga", "lepisma"));

    /**
     * clave del encantamiento -> sinonimos. El nombre en espanol ya esta en
     * Gui (enchantName), asi que aca solo van las otras formas de decirlo.
     */
    private static final Map<String, String[]> ENCHANT_ALIASES = Map.ofEntries(
            enc("protection", "defensa", "armadura"),
            enc("fire_protection", "fuego", "proteccion fuego", "anti fuego"),
            enc("feather_falling", "caida", "pluma", "caida suave"),
            enc("blast_protection", "explosion", "explosiones", "creeper", "tnt"),
            enc("projectile_protection", "proyectil", "proyectiles", "flechas"),
            enc("respiration", "respirar", "bucear", "agua"),
            enc("aqua_affinity", "afinidad", "minar bajo el agua", "acuatica"),
            enc("thorns", "espina", "pinchos", "reflejar"),
            enc("depth_strider", "agilidad", "nadar", "nadar rapido"),
            enc("frost_walker", "escarcha", "hielo", "congelar"),
            enc("soul_speed", "almas", "arena de almas", "velocidad"),
            enc("swift_sneak", "sigilo", "agacharse", "sneak"),
            enc("sharpness", "afilado", "afilada", "dano", "ataque", "espada"),
            enc("smite", "no muertos", "zombi", "esqueleto"),
            enc("bane_of_arthropods", "artropodos", "arana", "aranas", "insectos"),
            enc("knockback", "empuje", "empujar"),
            enc("fire_aspect", "igneo", "fuego", "quemar"),
            enc("looting", "saqueo", "saquear", "mas botin"),
            enc("sweeping_edge", "barrido", "barrer", "area"),
            enc("efficiency", "eficiente", "minar rapido", "rapidez"),
            enc("silk_touch", "seda", "toque sedoso"),
            enc("unbreaking", "irrompible", "durabilidad", "inquebrantable"),
            enc("fortune", "suerte", "mas drops"),
            enc("power", "fuerza", "arco", "dano arco"),
            enc("punch", "empuje arco", "golpe"),
            enc("flame", "fuego arco", "flechas de fuego"),
            enc("infinity", "infinito", "flechas infinitas"),
            enc("luck_of_the_sea", "pesca", "pescar", "suerte del mar"),
            enc("lure", "senuelo", "cebo", "pesca rapida"),
            enc("loyalty", "volver", "regresar", "tridente"),
            enc("impaling", "empalar", "tridente"),
            enc("riptide", "propulsion", "impulso", "tridente"),
            enc("channeling", "rayo", "trueno", "tormenta"),
            enc("multishot", "triple", "ballesta", "multiple"),
            enc("quick_charge", "carga rapida", "ballesta"),
            enc("piercing", "perforar", "atravesar", "ballesta"),
            enc("mending", "reparar", "remendar", "arreglar"),
            enc("density", "mazo", "maza"),
            enc("breach", "mazo", "armadura"),
            enc("wind_burst", "viento", "mazo", "rebote"),
            enc("binding_curse", "maldicion", "ligamiento", "atadura"),
            enc("vanishing_curse", "maldicion", "desaparicion", "desaparecer"));

    // ------------------------------------------------------------------
    // Nombres y busqueda
    // ------------------------------------------------------------------

    /** Nombre en espanol de un efecto del diccionario, o null si no esta. */
    public static String effectName(String key) {
        Names names = EFFECTS.get(key);
        return names != null ? names.label() : null;
    }

    /** Efectos del juego que coinciden con la busqueda, los mas parecidos primero. */
    public static List<PotionEffectType> effects(String query) {
        String q = normalize(query);
        List<Hit<PotionEffectType>> hits = new ArrayList<>();
        for (PotionEffectType type : Registry.POTION_EFFECT_TYPE) {
            String key = type.getKey().getKey();
            if (NOT_INFINITE.contains(key)) continue;
            String label = Gui.effectLabel(key);
            Names names = EFFECTS.get(key);
            int score = score(q, namesOf(key, label, names != null ? names.aliases() : null));
            if (score >= 0) hits.add(new Hit<>(type, score, normalize(label)));
        }
        return sorted(hits);
    }

    /** Encantamientos del juego que coinciden con la busqueda, los mas parecidos primero. */
    public static List<Enchantment> enchantments(String query) {
        String q = normalize(query);
        List<Hit<Enchantment>> hits = new ArrayList<>();
        for (Enchantment enchantment : Registry.ENCHANTMENT) {
            String key = enchantment.getKey().getKey();
            String label = Gui.enchantName(key);
            int score = score(q, namesOf(key, label, ENCHANT_ALIASES.get(key)));
            if (score >= 0) hits.add(new Hit<>(enchantment, score, normalize(label)));
        }
        return sorted(hits);
    }

    /** Minusculas, sin tildes y con "_" o "-" como espacios: "Resistencia al Fuego" -> "resistencia al fuego". */
    public static String normalize(String text) {
        if (text == null) return "";
        String plain = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return plain.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
    }

    /** Todos los nombres con los que se puede encontrar algo (clave en ingles, nombre y sinonimos), ya normalizados. */
    private static List<String> namesOf(String key, String label, String[] aliases) {
        List<String> names = new ArrayList<>();
        names.add(normalize(key));
        names.add(normalize(label));
        if (aliases != null) {
            for (String alias : aliases) {
                names.add(normalize(alias));
            }
        }
        return names;
    }

    /**
     * Que tan parecida es la busqueda a un elemento: 0 = igual a alguno de sus nombres,
     * 1 = alguno empieza igual, 2 = coincide con el comienzo de una palabra de alguno,
     * 3 = cada palabra buscada empieza alguna palabra de sus nombres. Devuelve -1 si no
     * coincide. Siempre se compara desde el comienzo de las palabras: "salto" encuentra
     * "Salto mejorado" y "super salto", pero no "asalto".
     */
    private static int score(String query, List<String> names) {
        if (query.isEmpty()) return -1;

        int best = -1;
        for (String name : names) {
            int s;
            if (name.equals(query)) s = 0;
            else if (name.startsWith(query)) s = 1;
            else if ((" " + name).contains(" " + query)) s = 2;
            else continue;
            if (best < 0 || s < best) best = s;
        }
        if (best >= 0) return best;

        // varias palabras: "resistencia fuego" encuentra "Resistencia al fuego"
        String all = " " + String.join(" | ", names);
        for (String word : query.split(" ")) {
            if (!all.contains(" " + word)) return -1;
        }
        return 3;
    }

    private static <T> List<T> sorted(List<Hit<T>> hits) {
        hits.sort(Comparator.comparingInt((Hit<T> hit) -> hit.score()).thenComparing(hit -> hit.label()));
        List<T> result = new ArrayList<>();
        for (Hit<T> hit : hits) {
            result.add(hit.item());
        }
        return result;
    }
}
