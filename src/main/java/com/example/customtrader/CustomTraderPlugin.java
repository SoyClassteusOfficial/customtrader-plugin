package com.example.customtrader;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class CustomTraderPlugin extends JavaPlugin {

    private NamespacedKey effectKey;
    private NamespacedKey traderKey;

    private final List<TradeOffer> trades = new ArrayList<>();
    private final Map<String, TradeOffer> offersByEffectKey = new LinkedHashMap<>();
    private final Set<PotionEffectType> managedEffectTypes = new HashSet<>();

    private TraderManager traderManager;
    private ArmorEffectManager armorEffectManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.effectKey = new NamespacedKey(this, "ct_effect");
        this.traderKey = new NamespacedKey(this, "ct_trader");

        loadTrades();

        this.traderManager = new TraderManager(this, traderKey, effectKey);
        this.armorEffectManager = new ArmorEffectManager(this, effectKey);

        int checkSeconds = Math.max(1, getConfig().getInt("spawn.check-interval-seconds", 1));
        int spawnSeconds = Math.max(5, getConfig().getInt("spawn.spawn-interval-seconds", 60));
        long checkTicks = checkSeconds * 20L;
        long spawnTicks = spawnSeconds * 20L;

        // Despawn fuera de zona + efectos de armadura: cada "checkTicks"
        Bukkit.getScheduler().runTaskTimer(this, traderManager::despawnCheck, checkTicks, checkTicks);
        Bukkit.getScheduler().runTaskTimer(this, armorEffectManager::tick, checkTicks, checkTicks);
        // Intento de generar un aldeano nuevo: cada "spawnTicks"
        Bukkit.getScheduler().runTaskTimer(this, traderManager::spawnCheck, spawnTicks, spawnTicks);

        CustomTraderCommand executor = new CustomTraderCommand(this, traderManager);
        if (getCommand("customtrader") != null) {
            getCommand("customtrader").setExecutor(executor);
            getCommand("customtrader").setTabCompleter(executor);
        }

        getLogger().info("CustomTrader habilitado con " + trades.size() + " ofertas cargadas.");
    }

    @Override
    public void onDisable() {
        getLogger().info("CustomTrader deshabilitado.");
    }

    /**
     * Lee la seccion "trades" del config.yml y reconstruye las listas internas.
     * Se puede llamar de nuevo en caliente con /customtrader reload.
     */
    public void loadTrades() {
        trades.clear();
        offersByEffectKey.clear();
        managedEffectTypes.clear();

        List<Map<?, ?>> rawList = getConfig().getMapList("trades");
        if (rawList.isEmpty()) {
            getLogger().warning("No hay ninguna oferta definida en la seccion 'trades' de config.yml");
        }

        for (Map<?, ?> map : rawList) {
            try {
                String name = toStr(map.get("name"), "Pieza Encantada");
                String colorName = toStr(map.get("color"), "white");
                String materialName = toStr(map.get("material"), "DIAMOND_CHESTPLATE");
                int protectionLevel = toInt(map.get("protection-level"), 4);
                String effectName = toStr(map.get("effect"), "RESISTANCE").toLowerCase(Locale.ROOT);
                int amplifier = toInt(map.get("amplifier"), 0);
                int priceEmeralds = toInt(map.get("price-emeralds"), 32);
                int maxUses = toInt(map.get("max-uses"), 5);

                Material material = Material.matchMaterial(materialName);
                PotionEffectType effectType = Registry.POTION_EFFECT_TYPE.get(NamespacedKey.minecraft(effectName));

                if (material == null) {
                    getLogger().warning("Material invalido '" + materialName + "' en la oferta '" + name + "' (se ignora esta oferta)");
                    continue;
                }
                if (effectType == null) {
                    getLogger().warning("Efecto invalido '" + effectName + "' en la oferta '" + name + "' (se ignora esta oferta)");
                    continue;
                }

                TradeOffer offer = new TradeOffer(name, colorName, material, protectionLevel,
                        effectType, amplifier, priceEmeralds, maxUses, effectName);

                trades.add(offer);
                offersByEffectKey.put(effectName, offer);
                managedEffectTypes.add(effectType);

            } catch (Exception ex) {
                getLogger().warning("Error leyendo una oferta de config.yml: " + ex.getMessage());
            }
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

    public NamespacedKey getTraderKey() {
        return traderKey;
    }

    public List<TradeOffer> getTrades() {
        return trades;
    }

    public Map<String, TradeOffer> getOffersByEffectKey() {
        return offersByEffectKey;
    }

    public Set<PotionEffectType> getManagedEffectTypes() {
        return managedEffectTypes;
    }
}
