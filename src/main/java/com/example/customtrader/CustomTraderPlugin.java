package com.example.customtrader;

import com.example.customtrader.gui.MenuListener;
import com.example.customtrader.gui.Prompts;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class CustomTraderPlugin extends JavaPlugin {

    public static final String DEFAULT_ANNOUNCE =
            "&d✦ &f¡El &dAldeano Mago &fha aparecido cerca del spawn!";

    private NamespacedKey effectKey;
    private NamespacedKey ampKey;
    private NamespacedKey traderKey;

    /** id (en minusculas) -> tipo de aldeano, en el orden de traders.yml */
    private final Map<String, TraderType> traders = new LinkedHashMap<>();
    /** todas las ofertas de todos los aldeanos (para /ct give) */
    private final List<TradeOffer> allOffers = new ArrayList<>();
    private final Set<PotionEffectType> managedEffectTypes = new HashSet<>();
    /** efecto -> amplificador de la primera oferta que lo usa (solo para items viejos sin ct_amp) */
    private final Map<String, Integer> legacyAmplifiers = new HashMap<>();

    private TraderStore store;
    private TraderManager traderManager;
    private ArmorEffectManager armorEffectManager;
    private Prompts prompts;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.effectKey = new NamespacedKey(this, "ct_effect");
        this.ampKey = new NamespacedKey(this, "ct_amp");
        this.traderKey = new NamespacedKey(this, "ct_trader");

        this.store = new TraderStore(this);
        this.store.init();
        loadTraders();

        this.traderManager = new TraderManager(this, traderKey);
        this.armorEffectManager = new ArmorEffectManager(this);
        this.prompts = new Prompts(this);

        getServer().getPluginManager().registerEvents(traderManager, this);
        getServer().getPluginManager().registerEvents(prompts, this);
        getServer().getPluginManager().registerEvents(new MenuListener(), this);

        int checkSeconds = Math.max(1, getConfig().getInt("spawn.check-interval-seconds", 1));
        long checkTicks = checkSeconds * 20L;

        // Cada "checkTicks": despawn por tiempo, barra de tiempo y revisar si toca spawnear
        Bukkit.getScheduler().runTaskTimer(this, traderManager::tick, checkTicks, checkTicks);
        // Cada "checkTicks": efectos de armadura
        Bukkit.getScheduler().runTaskTimer(this, armorEffectManager::tick, checkTicks, checkTicks);

        CustomTraderCommand executor = new CustomTraderCommand(this, traderManager);
        if (getCommand("customtrader") != null) {
            getCommand("customtrader").setExecutor(executor);
            getCommand("customtrader").setTabCompleter(executor);
        }

        getLogger().info("CustomTrader habilitado: " + traders.size() + " aldeano(s), "
                + allOffers.size() + " oferta(s) cargadas. Usa /ct para abrir el menu.");
    }

    @Override
    public void onDisable() {
        if (traderManager != null) traderManager.shutdown();
        getLogger().info("CustomTrader deshabilitado.");
    }

    /** Guarda un ajuste en config.yml (usado por el menu de ajustes). */
    public void saveSetting(String path, Object value) {
        store.backupIfStale();
        getConfig().set(path, value);
        saveConfig();
    }

    /**
     * Lee la seccion "traders" de traders.yml y reconstruye las listas internas.
     * Se llama al arrancar, con /customtrader reload y despues de cada cambio del menu.
     */
    public void loadTraders() {
        traders.clear();
        allOffers.clear();
        managedEffectTypes.clear();
        legacyAmplifiers.clear();

        ConfigurationSection section = store.config().getConfigurationSection("traders");
        if (section != null) {
            for (String id : section.getKeys(false)) {
                ConfigurationSection s = section.getConfigurationSection(id);
                if (s == null) continue;
                TraderType type = buildTrader(
                        id.toLowerCase(Locale.ROOT),
                        s.getString("display-name", id),
                        s.getInt("weight", 1),
                        s.getString("profession", "ARMORER"),
                        s.getString("announce", DEFAULT_ANNOUNCE),
                        s.getString("despawn-announce", ""),
                        s.getMapList("trades"));
                if (type != null) traders.put(type.id, type);
            }
        }

        if (traders.isEmpty()) {
            getLogger().warning("No hay ningun aldeano valido. Crea uno con /ct (menu) o revisa traders.yml");
        }
    }

    private TraderType buildTrader(String id, String displayName, int weight, String profession,
                                   String announce, String despawnAnnounce, List<Map<?, ?>> rawOffers) {
        List<TradeOffer> offers = new ArrayList<>();
        for (Map<?, ?> map : rawOffers) {
            TradeOffer offer = parseOffer(id, map, true);
            if (offer == null) continue;
            offers.add(offer);
            allOffers.add(offer);
            if (offer.effectType != null) {
                managedEffectTypes.add(offer.effectType);
                legacyAmplifiers.putIfAbsent(offer.effectKeyValue, offer.amplifier);
            }
        }
        if (offers.isEmpty()) {
            getLogger().warning("El aldeano '" + id + "' no tiene ofertas validas (se ignora).");
            return null;
        }
        return new TraderType(id, displayName, weight, profession, announce, despawnAnnounce, offers);
    }

    /**
     * Convierte una oferta de traders.yml en un TradeOffer. Devuelve null si es invalida.
     * Con log=false no escribe avisos en la consola (lo usa el menu).
     */
    public TradeOffer parseOffer(String traderId, Map<?, ?> map, boolean log) {
        try {
            String name = toStr(map.get("name"), "Item Especial");
            String colorName = toStr(map.get("color"), "white");
            String materialName = toStr(map.get("material"), "DIAMOND_CHESTPLATE");
            int amount = Math.max(1, Math.min(64, toInt(map.get("amount"), 1)));
            int amplifier = Math.max(0, toInt(map.get("amplifier"), 0));
            int maxUses = Math.max(1, toInt(map.get("max-uses"), 5));

            String currencyName = toStr(map.get("currency"), "EMERALD");
            int price = toInt(map.get("price"), toInt(map.get("price-emeralds"), 32));
            price = Math.max(1, Math.min(64, price));

            Material material = Material.matchMaterial(materialName);
            Material currency = Material.matchMaterial(currencyName);
            if (material == null || material.isAir() || !material.isItem()) {
                if (log) getLogger().warning("[" + traderId + "] Material invalido '" + materialName
                        + "' en la oferta '" + name + "' (se ignora esta oferta)");
                return null;
            }
            if (currency == null || currency.isAir() || !currency.isItem()) {
                if (log) getLogger().warning("[" + traderId + "] Moneda invalida '" + currencyName
                        + "' en la oferta '" + name + "' (se ignora esta oferta)");
                return null;
            }

            // Encantamientos: mapa "enchantments" + compatibilidad con "protection-level"
            Map<String, Integer> enchants = new LinkedHashMap<>();
            Object rawEnchants = map.get("enchantments");
            if (rawEnchants instanceof Map<?, ?> em) {
                for (Map.Entry<?, ?> e : em.entrySet()) {
                    int level = toInt(e.getValue(), 1);
                    if (level > 0) {
                        enchants.put(String.valueOf(e.getKey()).toLowerCase(Locale.ROOT), level);
                    }
                }
            }
            int legacyProtection = toInt(map.get("protection-level"), 0);
            if (legacyProtection > 0) enchants.putIfAbsent("protection", legacyProtection);

            // Efecto: opcional
            PotionEffectType effectType = null;
            String effectKeyValue = null;
            Object rawEffect = map.get("effect");
            if (rawEffect != null && !String.valueOf(rawEffect).isBlank()) {
                effectKeyValue = String.valueOf(rawEffect).toLowerCase(Locale.ROOT);
                effectType = Registry.POTION_EFFECT_TYPE.get(NamespacedKey.minecraft(effectKeyValue));
                if (effectType == null) {
                    if (log) getLogger().warning("[" + traderId + "] Efecto invalido '" + effectKeyValue
                            + "' en la oferta '" + name + "' (se ignora esta oferta)");
                    return null;
                }
            }

            return new TradeOffer(name, colorName, material, amount, enchants,
                    effectType, effectKeyValue, amplifier, currency, price, maxUses);
        } catch (Exception ex) {
            if (log) getLogger().warning("[" + traderId + "] Error leyendo una oferta: " + ex.getMessage());
            return null;
        }
    }

    private String toStr(Object o, String def) {
        return o != null ? String.valueOf(o) : def;
    }

    private int toInt(Object o, int def) {
        if (o instanceof Number) return ((Number) o).intValue();
        if (o == null) return def;
        try {
            return Integer.parseInt(o.toString());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public NamespacedKey getEffectKey() {
        return effectKey;
    }

    public NamespacedKey getAmpKey() {
        return ampKey;
    }

    public NamespacedKey getTraderKey() {
        return traderKey;
    }

    public TraderStore getStore() {
        return store;
    }

    public TraderManager getTraderManager() {
        return traderManager;
    }

    public Prompts getPrompts() {
        return prompts;
    }

    public Map<String, TraderType> getTraders() {
        return traders;
    }

    public List<TradeOffer> getAllOffers() {
        return allOffers;
    }

    public Set<PotionEffectType> getManagedEffectTypes() {
        return managedEffectTypes;
    }

    public int getLegacyAmplifier(String effectName) {
        return legacyAmplifiers.getOrDefault(effectName, 0);
    }
}
