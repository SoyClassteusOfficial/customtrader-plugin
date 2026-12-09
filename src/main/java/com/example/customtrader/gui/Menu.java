package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Base de todos los menus: un inventario cuyos huecos son botones.
 * Cada menu implementa build() y coloca items con set(...).
 */
public abstract class Menu implements InventoryHolder {

    /** Informacion del clic recibido. */
    public static final class Click {
        private final ClickType type;

        Click(ClickType type) {
            this.type = type;
        }

        public boolean left() {
            return type == ClickType.LEFT || type == ClickType.SHIFT_LEFT;
        }

        public boolean right() {
            return type == ClickType.RIGHT || type == ClickType.SHIFT_RIGHT;
        }

        public boolean shift() {
            return type == ClickType.SHIFT_LEFT || type == ClickType.SHIFT_RIGHT;
        }
    }

    private static final ItemStack FILLER = Gui.icon(Material.GRAY_STAINED_GLASS_PANE, " ");

    protected final CustomTraderPlugin plugin;
    protected final Player player;
    private final Inventory inventory;
    private final int size;
    private final Map<Integer, Consumer<Click>> actions = new HashMap<>();

    protected Menu(CustomTraderPlugin plugin, Player player, int size, String title) {
        this.plugin = plugin;
        this.player = player;
        this.size = size;
        this.inventory = Bukkit.createInventory(this, size, Gui.text(title));
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    /** Coloca los items y acciones de este menu. */
    protected abstract void build();

    public void open() {
        render();
        player.openInventory(inventory);
    }

    /** Vuelve a dibujar el menu que ya esta abierto (despues de cambiar algo). */
    public void refresh() {
        render();
    }

    private void render() {
        inventory.clear();
        actions.clear();
        build();
        for (int i = 0; i < size; i++) {
            if (inventory.getItem(i) == null) inventory.setItem(i, FILLER);
        }
    }

    protected void set(int slot, ItemStack item) {
        if (slot >= 0 && slot < size) inventory.setItem(slot, item);
    }

    protected void set(int slot, ItemStack item, Consumer<Click> action) {
        set(slot, item);
        actions.put(slot, action);
    }

    /** Boton "Volver" que abre otro menu. */
    protected void back(int slot, Supplier<Menu> target) {
        set(slot, Gui.icon(Material.ARROW, "&c« Volver"), c -> target.get().open());
    }

    void handle(int slot, ClickType type) {
        Consumer<Click> action = actions.get(slot);
        if (action != null) action.accept(new Click(type));
    }

    /** Mensaje en el chat solo para quien usa el menu. */
    protected void msg(String text) {
        player.sendMessage(Gui.LEGACY.deserialize("&6[CustomTrader] &f" + text));
    }

    // ------------------------------------------------------------------
    // Controles reutilizables (ajustes del config.yml)
    // ------------------------------------------------------------------

    /** Numero editable con clics: izq/der = +-paso, shift = +-paso grande. Se guarda en config.yml. */
    protected void numberSetting(int slot, Material material, String name, String path, int def,
                                 int step, int bigStep, int min, int max, String unit,
                                 Runnable after, List<String> help) {
        int value = plugin.getConfig().getInt(path, def);
        java.util.ArrayList<String> lore = new java.util.ArrayList<>(help);
        lore.add("");
        lore.add("&7Valor actual: &f&l" + value + (unit.isEmpty() ? "" : " " + unit));
        lore.add("");
        lore.add("&eClic izquierdo: &f+" + step + "   &eClic derecho: &f-" + step);
        lore.add("&eShift + clic: &f±" + bigStep);

        set(slot, Gui.icon(material, name, lore), c -> {
            int delta = c.shift() ? bigStep : step;
            int next = c.left() ? value + delta : c.right() ? value - delta : value;
            next = Math.max(min, Math.min(max, next));
            if (next != value) {
                plugin.saveSetting(path, next);
                if (after != null) after.run();
            }
            refresh();
        });
    }

    /** Interruptor si/no guardado en config.yml. */
    protected void toggleSetting(int slot, String name, String path, boolean def, List<String> help) {
        boolean on = plugin.getConfig().getBoolean(path, def);
        java.util.ArrayList<String> lore = new java.util.ArrayList<>(help);
        lore.add("");
        lore.add(on ? "&aACTIVADO" : "&cDESACTIVADO");
        lore.add("&eClic para cambiar");

        set(slot, Gui.icon(on ? Material.LIME_DYE : Material.GRAY_DYE, (on ? "&a" : "&7") + name, lore), c -> {
            plugin.saveSetting(path, !on);
            refresh();
        });
    }
}
