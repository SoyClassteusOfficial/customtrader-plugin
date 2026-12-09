package com.example.customtrader;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Guarda y edita los aldeanos en plugins/CustomTrader/traders.yml.
 * Es el archivo que escribe el menu del juego. Cada cambio se guarda y se
 * recarga al instante.
 */
public class TraderStore {

    private static final long BACKUP_EVERY_MILLIS = 10L * 60_000L;
    private static final int KEEP_BACKUPS = 15;

    private final CustomTraderPlugin plugin;
    private final File file;
    private YamlConfiguration cfg = new YamlConfiguration();
    private long lastBackup = 0L;

    public TraderStore(CustomTraderPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "traders.yml");
    }

    // ------------------------------------------------------------------
    // Carga / guardado
    // ------------------------------------------------------------------

    public void init() {
        plugin.getDataFolder().mkdirs();
        if (!file.exists()) {
            YamlConfiguration fresh = new YamlConfiguration();
            ConfigurationSection old = plugin.getConfig().getConfigurationSection("traders");

            if (old != null) {
                // v1.1: los aldeanos estaban dentro de config.yml
                fresh.createSection("traders", toMap(old));
                plugin.getLogger().info("Aldeanos de config.yml migrados a traders.yml");
            } else if (plugin.getConfig().isList("trades")) {
                // v1.0: una sola lista de ofertas
                Map<String, Object> mago = Presets.create("mago", "Aldeano Mago");
                mago.put("trades", deepCopy(plugin.getConfig().getMapList("trades")));
                Map<String, Object> all = new LinkedHashMap<>();
                all.put("mago", mago);
                fresh.createSection("traders", all);
                plugin.getLogger().info("Ofertas de config.yml (v1.0) migradas a traders.yml");
            } else {
                Map<String, Object> all = new LinkedHashMap<>();
                all.put("mago", Presets.create("mago", "Aldeano Mago"));
                fresh.createSection("traders", all);
            }

            boolean migrated = old != null || plugin.getConfig().isList("trades");
            try {
                fresh.save(file);
            } catch (IOException e) {
                plugin.getLogger().warning("No se pudo crear traders.yml: " + e.getMessage());
                migrated = false;
            }

            if (migrated) {
                // Los aldeanos ya viven en traders.yml: se quitan de config.yml para que no queden duplicados.
                backupNow();
                plugin.getConfig().set("traders", null);
                plugin.getConfig().set("trades", null);
                plugin.saveConfig();
            }
        }
        reload();
    }

    public void reload() {
        cfg = YamlConfiguration.loadConfiguration(file);
    }

    public YamlConfiguration config() {
        return cfg;
    }

    public void save() {
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("No se pudo guardar traders.yml: " + e.getMessage());
        }
    }

    /** Guarda el archivo y reconstruye los aldeanos del plugin. */
    public void commit() {
        save();
        plugin.loadTraders();
    }

    // ------------------------------------------------------------------
    // Lectura
    // ------------------------------------------------------------------

    public List<String> ids() {
        ConfigurationSection s = cfg.getConfigurationSection("traders");
        return s == null ? new ArrayList<>() : new ArrayList<>(s.getKeys(false));
    }

    public boolean exists(String id) {
        return cfg.isConfigurationSection("traders." + id);
    }

    public String str(String id, String key, String def) {
        return cfg.getString("traders." + id + "." + key, def);
    }

    public int integer(String id, String key, int def) {
        return cfg.getInt("traders." + id + "." + key, def);
    }

    /** Copia editable de las ofertas del aldeano (el orden es el de la tienda). */
    public List<Map<String, Object>> offers(String id) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<?, ?> raw : cfg.getMapList("traders." + id + ".trades")) {
            result.add(copyMap(raw));
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Escritura
    // ------------------------------------------------------------------

    public void set(String id, String key, Object value) {
        cfg.set("traders." + id + "." + key, value);
        commit();
    }

    public void setOffers(String id, List<Map<String, Object>> offers) {
        cfg.set("traders." + id + ".trades", offers);
        commit();
    }

    public void create(String id, String displayName, String presetKey) {
        cfg.createSection("traders." + id, Presets.create(presetKey, displayName));
        commit();
    }

    public void delete(String id) {
        cfg.set("traders." + id, null);
        commit();
    }

    /** Duplica un aldeano y devuelve el id de la copia. */
    public String duplicate(String id) {
        ConfigurationSection src = cfg.getConfigurationSection("traders." + id);
        if (src == null) return null;
        String newId = uniqueId(id + "-copia");
        Map<String, Object> copy = toMap(src);
        copy.put("display-name", str(id, "display-name", id) + " (copia)");
        cfg.createSection("traders." + newId, copy);
        commit();
        return newId;
    }

    /** Devuelve un id que no exista todavia (base, base-2, base-3...). */
    public String uniqueId(String base) {
        String id = base;
        int n = 2;
        while (exists(id)) {
            id = base + "-" + n++;
        }
        return id;
    }

    // ------------------------------------------------------------------
    // Copias de seguridad
    // ------------------------------------------------------------------

    /** Hace una copia si pasaron mas de 10 minutos desde la ultima. */
    public void backupIfStale() {
        if (System.currentTimeMillis() - lastBackup > BACKUP_EVERY_MILLIS) {
            backupNow();
        }
    }

    public void backupNow() {
        lastBackup = System.currentTimeMillis();
        File dir = new File(plugin.getDataFolder(), "backups");
        dir.mkdirs();
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());

        copyInto(dir, file, "traders", stamp);
        copyInto(dir, new File(plugin.getDataFolder(), "config.yml"), "config", stamp);
    }

    private void copyInto(File dir, File source, String prefix, String stamp) {
        if (!source.exists()) return;
        try {
            Files.copy(source.toPath(), new File(dir, prefix + "-" + stamp + ".yml").toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            plugin.getLogger().warning("No se pudo crear la copia de " + source.getName() + ": " + e.getMessage());
            return;
        }
        File[] old = dir.listFiles((d, name) -> name.startsWith(prefix + "-") && name.endsWith(".yml"));
        if (old == null || old.length <= KEEP_BACKUPS) return;
        Arrays.sort(old, Comparator.comparing(File::getName).reversed());
        for (int i = KEEP_BACKUPS; i < old.length; i++) {
            if (!old[i].delete()) {
                plugin.getLogger().fine("No se pudo borrar la copia antigua " + old[i].getName());
            }
        }
    }

    // ------------------------------------------------------------------
    // Utilidades de copia profunda
    // ------------------------------------------------------------------

    public static Map<String, Object> toMap(ConfigurationSection section) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (String key : section.getKeys(false)) {
            map.put(key, deepCopy(section.get(key)));
        }
        return map;
    }

    private static Map<String, Object> copyMap(Map<?, ?> raw) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (Map.Entry<?, ?> e : raw.entrySet()) {
            map.put(String.valueOf(e.getKey()), deepCopy(e.getValue()));
        }
        return map;
    }

    private static Object deepCopy(Object o) {
        if (o instanceof ConfigurationSection cs) return toMap(cs);
        if (o instanceof Map<?, ?> m) return copyMap(m);
        if (o instanceof List<?> l) {
            List<Object> copy = new ArrayList<>();
            for (Object x : l) copy.add(deepCopy(x));
            return copy;
        }
        return o;
    }

    /** Convierte un texto cualquiera en un id simple: "Mago Oscuro!" -> "mago-oscuro". */
    public static String slug(String text) {
        String n = java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        n = n.toLowerCase(Locale.ROOT).replaceAll("&[0-9a-fk-or]", "")
                .replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        return n.isEmpty() ? "aldeano" : n;
    }
}
