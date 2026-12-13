package com.example.customtrader;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.SoundCategory;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class TraderManager implements Listener {

    private static final LegacyComponentSerializer SERIALIZER =
            LegacyComponentSerializer.builder().character('&').hexColors().build();

    /** Un aldeano con barra de tiempo visible para todos. */
    private static final class Active {
        final BossBar bar;
        final String name;
        final long endMillis;
        final long totalMillis;

        Active(BossBar bar, String name, long endMillis, long totalMillis) {
            this.bar = bar;
            this.name = name;
            this.endMillis = endMillis;
            this.totalMillis = totalMillis;
        }
    }

    private final Map<UUID, Active> active = new HashMap<>();

    private final CustomTraderPlugin plugin;
    private final NamespacedKey traderKey;
    private final NamespacedKey typeKey;
    private final NamespacedKey spawnedKey;

    /** Momento (millis) en que toca el proximo spawn automatico. */
    private long nextSpawnMillis;

    public TraderManager(CustomTraderPlugin plugin, NamespacedKey traderKey) {
        this.plugin = plugin;
        this.traderKey = traderKey;
        this.typeKey = new NamespacedKey(plugin, "ct_type");
        this.spawnedKey = new NamespacedKey(plugin, "ct_spawned");
        // El primer spawn ocurre cuando el servidor lleva "interval-minutes" encendido.
        scheduleNext();
    }

    // ------------------------------------------------------------------
    // Configuracion de tiempos
    // ------------------------------------------------------------------

    private long intervalMillis() {
        return Math.max(1L, plugin.getConfig().getLong("spawn.interval-minutes", 120L)) * 60_000L;
    }

    /** 0 o menos = los aldeanos no desaparecen por tiempo. */
    private long lifetimeMillis() {
        return plugin.getConfig().getLong("spawn.lifetime-minutes", 20L) * 60_000L;
    }

    /** Reinicia la cuenta: el proximo aldeano sale dentro de "interval-minutes". */
    public void scheduleNext() {
        nextSpawnMillis = System.currentTimeMillis() + intervalMillis();
    }

    public long millisUntilNextSpawn() {
        return Math.max(0L, nextSpawnMillis - System.currentTimeMillis());
    }

    // ------------------------------------------------------------------
    // Tick principal (cada check-interval-seconds)
    // ------------------------------------------------------------------

    public void tick() {
        despawnCheck();
        updateBars();

        if (System.currentTimeMillis() >= nextSpawnMillis) {
            scheduleNext();
            int max = plugin.getConfig().getInt("spawn.max-traders", 1);
            if (countTraders() >= max) return;
            spawn(null);
        }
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

    private boolean isExpired(Villager villager, long now, long lifetime) {
        Long spawned = villager.getPersistentDataContainer().get(spawnedKey, PersistentDataType.LONG);
        if (spawned == null) return true; // aldeano de la version vieja, sin hora de spawn
        return now - spawned >= lifetime;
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

    /** Lista los aldeanos nuestros que estan vivos ahora mismo (en zonas cargadas). */
    public List<Villager> findTraders() {
        List<Villager> result = new ArrayList<>();
        World world = getWorld();
        if (world == null) return result;
        for (Villager villager : world.getEntitiesByClass(Villager.class)) {
            if (isOurs(villager)) result.add(villager);
        }
        return result;
    }

    /** Id del tipo de aldeano (ej. "mago"), o "?" si no se sabe. */
    public String typeIdOf(Villager villager) {
        String id = villager.getPersistentDataContainer().get(typeKey, PersistentDataType.STRING);
        return id != null ? id : "?";
    }

    /** Millis que le quedan al aldeano antes de irse; -1 si no se va por tiempo. */
    public long remainingMillis(Villager villager) {
        long lifetime = lifetimeMillis();
        if (lifetime <= 0) return -1L;
        Long spawned = villager.getPersistentDataContainer().get(spawnedKey, PersistentDataType.LONG);
        if (spawned == null) return 0L;
        return Math.max(0L, lifetime - (System.currentTimeMillis() - spawned));
    }

    /** Elimina todos los aldeanos nuestros (sin mensaje). Devuelve cuantos habia. */
    public int clearAll() {
        World world = getWorld();
        if (world == null) return 0;
        int count = 0;
        for (Villager villager : world.getEntitiesByClass(Villager.class)) {
            if (isOurs(villager)) {
                villager.remove();
                count++;
            }
        }
        shutdown(); // quita todas las barras de tiempo
        return count;
    }

    // ------------------------------------------------------------------
    // Despawn por tiempo
    // ------------------------------------------------------------------

    public void despawnCheck() {
        long lifetime = lifetimeMillis();
        if (lifetime <= 0) return;

        World world = getWorld();
        if (world == null) return;

        long now = System.currentTimeMillis();
        for (Villager villager : world.getEntitiesByClass(Villager.class)) {
            if (!isOurs(villager)) continue;
            if (!isExpired(villager, now, lifetime)) continue;

            String typeId = villager.getPersistentDataContainer().get(typeKey, PersistentDataType.STRING);
            TraderType type = typeId != null ? plugin.getTraders().get(typeId) : null;
            if (type != null) announce(type.despawnMessage);
            removeBar(villager.getUniqueId());
            villager.remove();
        }
    }

    /**
     * Si un aldeano estaba en una zona descargada cuando le toco irse, se elimina
     * apenas esa zona se vuelve a cargar.
     */
    @EventHandler
    public void onEntitiesLoad(EntitiesLoadEvent event) {
        long lifetime = lifetimeMillis();
        if (lifetime <= 0) return;

        long now = System.currentTimeMillis();
        for (Entity entity : event.getEntities()) {
            if (entity instanceof Villager villager && isOurs(villager) && isExpired(villager, now, lifetime)) {
                Bukkit.getScheduler().runTask(plugin, villager::remove);
            }
        }
    }

    // ------------------------------------------------------------------
    // Spawn
    // ------------------------------------------------------------------

    /**
     * Genera un aldeano. Si "forced" es null elige un tipo al azar segun su peso.
     * Devuelve el aldeano, o null si no se pudo.
     */
    public Villager spawn(TraderType forced) {
        World world = getWorld();
        if (world == null) return null;

        TraderType type = forced != null ? forced : pickRandomType();
        if (type == null) {
            plugin.getLogger().warning("No hay aldeanos definidos, no se genera nada.");
            return null;
        }

        Location loc = findLocation(world);
        if (loc == null) {
            plugin.getLogger().warning("No se encontro un lugar valido para el aldeano dentro de la zona.");
            return null;
        }

        Villager villager = (Villager) world.spawnEntity(loc, EntityType.VILLAGER);
        villager.setProfession(resolveProfession(type.professionName));
        villager.setVillagerLevel(5);
        villager.setPersistent(true);
        villager.setRemoveWhenFarAway(false); // se va por tiempo, no por distancia
        villager.setGlowing(plugin.getConfig().getBoolean("spawn.glowing", true));
        villager.setInvulnerable(plugin.getConfig().getBoolean("extras.invulnerable", true));

        villager.getPersistentDataContainer().set(traderKey, PersistentDataType.BYTE, (byte) 1);
        villager.getPersistentDataContainer().set(typeKey, PersistentDataType.STRING, type.id);
        villager.getPersistentDataContainer().set(spawnedKey, PersistentDataType.LONG, System.currentTimeMillis());

        villager.setRecipes(buildRecipes(type));

        registerBar(villager, type);
        announceSpawn(type, loc);
        return villager;
    }

    /** Arma las ofertas de la tienda de un tipo de aldeano (tambien se usa para la vista previa del menu). */
    public List<MerchantRecipe> buildRecipes(TraderType type) {
        List<MerchantRecipe> recipes = new ArrayList<>();
        for (TradeOffer offer : type.offers) {
            ItemStack cost = new ItemStack(offer.currency, offer.price);
            MerchantRecipe recipe = new MerchantRecipe(buildResultItem(offer), offer.maxUses);
            recipe.addIngredient(cost);
            recipe.setExperienceReward(true);
            recipes.add(recipe);
        }
        return recipes;
    }

    // ------------------------------------------------------------------
    // Aviso de aparicion: chat, titulo, sonido, relampago
    // ------------------------------------------------------------------

    private void announceSpawn(TraderType type, Location loc) {
        announce(type.announceMessage); // sin coordenadas, a proposito

        if (plugin.getConfig().getBoolean("extras.title", true)) {
            Component main = SERIALIZER.deserialize("&d✦ &f" + type.displayName + " &d✦");
            Component sub = SERIALIZER.deserialize(plugin.getConfig().getString(
                    "extras.title-subtitle", "&7¡Ha aparecido cerca del spawn!"));
            Title title = Title.title(main, sub);
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.showTitle(title);
            }
        }

        if (plugin.getConfig().getBoolean("extras.sound", true)) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.playSound(player.getLocation(), "block.bell.use", SoundCategory.MASTER, 1.0f, 1.0f);
            }
        }

        if (plugin.getConfig().getBoolean("extras.lightning", false)) {
            loc.getWorld().strikeLightningEffect(loc);
        }
    }

    // ------------------------------------------------------------------
    // Barra de tiempo restante
    // ------------------------------------------------------------------

    private Component barTitle(String name, long remainingMillis) {
        long seconds = Math.max(0L, remainingMillis / 1000L);
        return SERIALIZER.deserialize("&d✦ &f" + name + " &7se va en &e"
                + (seconds / 60) + ":" + String.format("%02d", seconds % 60));
    }

    private void registerBar(Villager villager, TraderType type) {
        long life = lifetimeMillis();
        if (life <= 0 || !plugin.getConfig().getBoolean("extras.bossbar", true)) return;

        BossBar bar = BossBar.bossBar(barTitle(type.displayName, life), 1.0f,
                BossBar.Color.PURPLE, BossBar.Overlay.PROGRESS);
        active.put(villager.getUniqueId(),
                new Active(bar, type.displayName, System.currentTimeMillis() + life, life));
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.showBossBar(bar);
        }
    }

    private void updateBars() {
        if (active.isEmpty()) return;
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<UUID, Active>> it = active.entrySet().iterator();
        while (it.hasNext()) {
            Active a = it.next().getValue();
            long remaining = a.endMillis - now;
            if (remaining <= 0) {
                hide(a);
                it.remove();
                continue;
            }
            a.bar.name(barTitle(a.name, remaining));
            a.bar.progress(Math.max(0.0f, Math.min(1.0f, (float) remaining / (float) a.totalMillis)));
        }
    }

    private void hide(Active a) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.hideBossBar(a.bar);
        }
    }

    private void removeBar(UUID id) {
        Active a = active.remove(id);
        if (a != null) hide(a);
    }

    /** Quita todas las barras (al apagar el plugin o al limpiar todos los aldeanos). */
    public void shutdown() {
        for (Active a : active.values()) {
            hide(a);
        }
        active.clear();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        for (Active a : active.values()) {
            event.getPlayer().showBossBar(a.bar);
        }
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        removeBar(event.getEntity().getUniqueId());
    }

    private TraderType pickRandomType() {
        List<TraderType> list = new ArrayList<>(plugin.getTraders().values());
        if (list.isEmpty()) return null;

        int total = 0;
        for (TraderType t : list) total += Math.max(0, t.weight);
        if (total <= 0) return list.get(ThreadLocalRandom.current().nextInt(list.size()));

        int roll = ThreadLocalRandom.current().nextInt(total);
        for (TraderType t : list) {
            roll -= Math.max(0, t.weight);
            if (roll < 0) return t;
        }
        return list.get(0);
    }

    /** Busca un punto al azar dentro de la zona, sobre suelo firme (no agua ni copas de arboles). */
    private Location findLocation(World world) {
        int centerX = plugin.getConfig().getInt("spawn.center-x", 0);
        int centerZ = plugin.getConfig().getInt("spawn.center-z", 0);
        int half = Math.max(1, plugin.getConfig().getInt("spawn.half-size", 500));

        for (int i = 0; i < 30; i++) {
            int x = centerX + ThreadLocalRandom.current().nextInt(-half, half + 1);
            int z = centerZ + ThreadLocalRandom.current().nextInt(-half, half + 1);

            Block ground = world.getHighestBlockAt(x, z);
            if (ground.isLiquid() || Tag.LEAVES.isTagged(ground.getType())) continue;

            Location loc = new Location(world, x + 0.5, ground.getY() + 1, z + 0.5);
            if (!world.getWorldBorder().isInside(loc)) continue;
            return loc;
        }
        return null;
    }

    private Villager.Profession resolveProfession(String name) {
        try {
            Object value = Villager.Profession.class.getField(name.toUpperCase(Locale.ROOT)).get(null);
            if (value instanceof Villager.Profession profession) return profession;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // cae al valor por defecto
        }
        plugin.getLogger().warning("Profesion invalida '" + name + "', se usa ARMORER.");
        return Villager.Profession.ARMORER;
    }

    // ------------------------------------------------------------------
    // Mensajes
    // ------------------------------------------------------------------

    /** Envia un mensaje (con codigos & de color) a todos los jugadores y a la consola. */
    public void announce(String raw) {
        if (raw == null || raw.isBlank()) return;
        Component message = SERIALIZER.deserialize(raw);
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(message);
        }
        Bukkit.getConsoleSender().sendMessage(message);
    }

    // ------------------------------------------------------------------
    // Items
    // ------------------------------------------------------------------

    /** Arma el ItemStack final: nombre, encantamientos y la marca invisible del efecto. */
    public ItemStack buildResultItem(TradeOffer offer) {
        ItemStack item = new ItemStack(offer.material, offer.amount);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(styledName(offer));

        for (Map.Entry<String, Integer> entry : offer.enchantments.entrySet()) {
            Enchantment enchantment = Registry.ENCHANTMENT.get(NamespacedKey.minecraft(entry.getKey()));
            if (enchantment != null) {
                meta.addEnchant(enchantment, entry.getValue(), true);
            } else {
                plugin.getLogger().warning("Encantamiento invalido '" + entry.getKey()
                        + "' en la oferta '" + offer.name + "'");
            }
        }

        if (offer.effectKeyValue != null) {
            meta.getPersistentDataContainer().set(plugin.getEffectKey(), PersistentDataType.STRING, offer.effectKeyValue);
            meta.getPersistentDataContainer().set(plugin.getAmpKey(), PersistentDataType.INTEGER, offer.amplifier);
            // Cuando esta activo. Sin marca = armadura, asi los items de siempre quedan iguales.
            if (offer.effectMode != EffectMode.ARMOR) {
                meta.getPersistentDataContainer().set(plugin.getModeKey(), PersistentDataType.STRING, offer.effectMode.key);
            }
            if (offer.effectMode == EffectMode.COST) {
                meta.getPersistentDataContainer().set(plugin.getSlotsKey(), PersistentDataType.INTEGER, offer.blockSlots);
            }
        }

        item.setItemMeta(meta);
        return item;
    }

    /** El nombre con su color y las decoraciones activadas (negrita, subrayado, etc.). */
    private Component styledName(TradeOffer offer) {
        Component name = Component.text(offer.name)
                .color(resolveColor(offer.colorName))
                // los items ponen el nombre en cursiva solos: solo se deja si se activo
                .decoration(TextDecoration.ITALIC, offer.decorations.contains(TextDecoration.ITALIC));
        for (TextDecoration decoration : offer.decorations) {
            if (decoration != TextDecoration.ITALIC) name = name.decoration(decoration, true);
        }
        return name;
    }

    private NamedTextColor resolveColor(String name) {
        NamedTextColor color = NamedTextColor.NAMES.value(name.toLowerCase(Locale.ROOT));
        return color != null ? color : NamedTextColor.WHITE;
    }
}
