package com.example.customtrader;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class TraderManager {

    private final CustomTraderPlugin plugin;
    private final NamespacedKey traderKey;
    private final NamespacedKey effectKey;

    public TraderManager(CustomTraderPlugin plugin, NamespacedKey traderKey, NamespacedKey effectKey) {
        this.plugin = plugin;
        this.traderKey = traderKey;
        this.effectKey = effectKey;
    }

    private World getWorld() {
        String name = plugin.getConfig().getString("spawn.world", "world");
        World world = Bukkit.getWorld(name);
        if (world == null) {
            plugin.getLogger().warning("El mundo '" + name + "' no existe (revisa spawn.world en config.yml)");
        }
        return world;
    }

    private boolean isOurs(Villager villager) {
        Byte value = villager.getPersistentDataContainer().get(traderKey, PersistentDataType.BYTE);
        return value != null && value == (byte) 1;
    }

    /** Cuenta cuantos aldeanos nuestros estan vivos ahora mismo. */
    public int countTraders() {
        World world = getWorld();
        if (world == null) return 0;
        int count = 0;
        for (Villager villager : world.getEntitiesByClass(Villager.class)) {
            if (isOurs(villager)) count++;
        }
        return count;
    }

    /** Se llama cada "check-interval-seconds". Elimina a los que quedaron fuera de la zona. */
    public void despawnCheck() {
        World world = getWorld();
        if (world == null) return;

        int centerX = plugin.getConfig().getInt("spawn.center-x", 0);
        int centerZ = plugin.getConfig().getInt("spawn.center-z", 0);
        int half = plugin.getConfig().getInt("spawn.half-size", 500);

        for (Villager villager : world.getEntitiesByClass(Villager.class)) {
            if (!isOurs(villager)) continue;
            Location loc = villager.getLocation();
            boolean dentro = loc.getBlockX() >= centerX - half && loc.getBlockX() <= centerX + half
                    && loc.getBlockZ() >= centerZ - half && loc.getBlockZ() <= centerZ + half;
            if (!dentro) {
                villager.remove();
            }
        }
    }

    /** Se llama cada "spawn-interval-seconds". Genera uno nuevo si hay lugar. */
    public void spawnCheck() {
        int max = plugin.getConfig().getInt("spawn.max-traders", 3);
        if (countTraders() >= max) return;
        forceSpawn();
    }

    /** Fuerza un intento de spawn ahora mismo (usado por /customtrader spawn). */
    public void forceSpawn() {
        World world = getWorld();
        if (world == null) return;

        if (plugin.getTrades().isEmpty()) {
            plugin.getLogger().warning("No hay ofertas cargadas, no se genera el aldeano.");
            return;
        }

        int centerX = plugin.getConfig().getInt("spawn.center-x", 0);
        int centerZ = plugin.getConfig().getInt("spawn.center-z", 0);
        int half = plugin.getConfig().getInt("spawn.half-size", 500);

        int x = centerX + ThreadLocalRandom.current().nextInt(-half, half + 1);
        int z = centerZ + ThreadLocalRandom.current().nextInt(-half, half + 1);
        int y = world.getHighestBlockYAt(x, z) + 1;

        spawnAt(new Location(world, x + 0.5, y, z + 0.5));
    }

    /** Crea al aldeano en una ubicacion concreta, con todas sus ofertas. */
    public void spawnAt(Location loc) {
        Villager villager = (Villager) loc.getWorld().spawnEntity(loc, EntityType.VILLAGER);
        villager.setProfession(Villager.Profession.ARMORER);
        villager.setVillagerLevel(5);
        // Deja que se pueda despawnear solo si no hay jugadores cerca, como un mob normal.
        // OJO: a proposito NO le ponemos nombre personalizado, porque eso lo haria persistente
        // y anularia este comportamiento.
        villager.setRemoveWhenFarAway(true);
        villager.getPersistentDataContainer().set(traderKey, PersistentDataType.BYTE, (byte) 1);

        List<MerchantRecipe> recipes = new ArrayList<>();
        for (TradeOffer offer : plugin.getTrades()) {
            ItemStack cost = new ItemStack(Material.EMERALD, offer.priceEmeralds);
            ItemStack result = buildResultItem(offer);

            MerchantRecipe recipe = new MerchantRecipe(result, offer.maxUses);
            recipe.addIngredient(cost);
            recipe.setExperienceReward(true);
            recipes.add(recipe);
        }
        villager.setRecipes(recipes);
    }

    /** Arma el ItemStack final: nombre, encantamiento y la marca invisible del efecto. */
    public ItemStack buildResultItem(TradeOffer offer) {
        ItemStack item = new ItemStack(offer.material);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text(offer.name)
                .color(resolveColor(offer.colorName))
                .decoration(TextDecoration.ITALIC, false));

        if (offer.protectionLevel > 0) {
            Enchantment protection = Registry.ENCHANTMENT.get(NamespacedKey.minecraft("protection"));
            if (protection != null) {
                meta.addEnchant(protection, offer.protectionLevel, true);
            }
        }

        // Esta es la "marca" invisible que lee ArmorEffectManager para saber que efecto dar.
        meta.getPersistentDataContainer().set(effectKey, PersistentDataType.STRING, offer.effectKeyValue);

        item.setItemMeta(meta);
        return item;
    }

    private NamedTextColor resolveColor(String name) {
        NamedTextColor color = NamedTextColor.NAMES.value(name.toLowerCase(Locale.ROOT));
        return color != null ? color : NamedTextColor.WHITE;
    }
}
