package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import org.bukkit.Material;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Editar los encantamientos de una oferta (todos los que existen en el juego, con buscador). */
public class EnchantMenu extends Menu {

    private static final int PER_PAGE = 45;

    private final String traderId;
    private final int index;
    private int page;
    /** lo que se busco; vacio = todos los encantamientos */
    private final String filter;

    public EnchantMenu(CustomTraderPlugin plugin, Player player, String traderId, int index, int page) {
        this(plugin, player, traderId, index, page, "");
    }

    public EnchantMenu(CustomTraderPlugin plugin, Player player, String traderId, int index, int page,
                       String filter) {
        super(plugin, player, 54, "&8CustomTrader &7» &0Encantamientos");
        this.traderId = traderId;
        this.index = index;
        this.page = page;
        this.filter = filter == null ? "" : filter.trim();
    }

    private Map<String, Integer> current() {
        Map<String, Integer> result = new LinkedHashMap<>();
        List<Map<String, Object>> list = plugin.getStore().offers(traderId);
        if (index >= 0 && index < list.size()) {
            Object raw = list.get(index).get("enchantments");
            if (raw instanceof Map<?, ?> m) {
                for (Map.Entry<?, ?> e : m.entrySet()) {
                    int lvl = e.getValue() instanceof Number n ? n.intValue() : 0;
                    if (lvl > 0) result.put(String.valueOf(e.getKey()), lvl);
                }
            }
        }
        return result;
    }

    @Override
    protected void build() {
        Map<String, Integer> have = current();

        // Sin busqueda: todos, por orden alfabetico. Con busqueda: los que coinciden, los mas parecidos primero.
        List<Enchantment> all = new ArrayList<>();
        if (filter.isEmpty()) {
            for (Enchantment e : Registry.ENCHANTMENT) {
                all.add(e);
            }
            all.sort(Comparator.comparing((Enchantment e) -> e.getKey().getKey()));
        } else {
            all.addAll(SearchDict.enchantments(filter));
        }

        int pages = Math.max(1, (all.size() + PER_PAGE - 1) / PER_PAGE);
        if (page >= pages) page = pages - 1;
        if (page < 0) page = 0;

        int start = page * PER_PAGE;
        for (int i = start; i < all.size() && i < start + PER_PAGE; i++) {
            Enchantment enchantment = all.get(i);
            String key = enchantment.getKey().getKey();
            int level = have.getOrDefault(key, 0);
            int max = enchantment.getMaxLevel();

            List<String> lore = new ArrayList<>();
            lore.add(level > 0 ? "&7Nivel actual: &a&l" + Gui.roman(level) : "&7Sin este encantamiento");
            lore.add("&7Nivel máximo normal: &f" + Gui.roman(max));
            lore.add("");
            lore.add("&eClic izquierdo: &f+1 nivel");
            lore.add("&eClic derecho: &f-1 nivel");
            lore.add("&eShift + izquierdo: &fnivel máximo");
            lore.add("&eShift + derecho: &fquitarlo");

            set(i - start, Gui.icon(level > 0 ? Material.ENCHANTED_BOOK : Material.BOOK,
                            (level > 0 ? "&a" : "&7") + Gui.enchantName(key), lore),
                    c -> {
                        int next = c.shift() ? (c.left() ? max : 0)
                                : c.left() ? level + 1 : c.right() ? level - 1 : level;
                        next = Math.max(0, Math.min(10, next));
                        if (next == level) {
                            refresh();
                            return;
                        }
                        int finalNext = next;
                        OfferMenu.update(plugin, traderId, index, o -> {
                            Map<String, Object> en = new LinkedHashMap<>();
                            if (o.get("enchantments") instanceof Map<?, ?> m) {
                                for (Map.Entry<?, ?> e : m.entrySet()) {
                                    en.put(String.valueOf(e.getKey()), e.getValue());
                                }
                            }
                            if (finalNext <= 0) en.remove(key);
                            else en.put(key, finalNext);
                            if (en.isEmpty()) o.remove("enchantments");
                            else o.put("enchantments", en);
                        });
                        refresh();
                    });
        }

        if (all.isEmpty()) {
            set(22, Gui.icon(Material.BARRIER, "&cSin resultados",
                    "&7Ningún encantamiento coincide con", "&f" + Gui.cut(filter, 30)));
        }

        // Buscador: abre un yunque para escribir
        List<String> searchLore = new ArrayList<>();
        searchLore.add("&7Escribe parte del nombre, en español");
        searchLore.add("&7o en inglés. Ej: &fproteccion&7, &ffilo&7, &fmending");
        searchLore.add("");
        if (!filter.isEmpty()) {
            searchLore.add("&7Búsqueda: &f" + Gui.cut(filter, 24));
            searchLore.add("&7Resultados: &f" + all.size());
            searchLore.add("");
        }
        searchLore.add("&eClic para buscar");
        set(47, Gui.icon(Material.COMPASS, "&b&lBuscar encantamiento", searchLore), c ->
                plugin.getAnvilSearch().ask(player, "&8Buscar encantamiento", filter,
                        text -> new EnchantMenu(plugin, player, traderId, index, 0, text).open(),
                        () -> new EnchantMenu(plugin, player, traderId, index, page, filter).open()));

        if (!filter.isEmpty()) {
            set(51, Gui.icon(Material.REDSTONE, "&c&lQuitar búsqueda", "&7Vuelve a mostrar todos."),
                    c -> new EnchantMenu(plugin, player, traderId, index, 0, "").open());
        }

        back(49, () -> new OfferMenu(plugin, player, traderId, index));
        if (page > 0) {
            set(45, Gui.icon(Material.ARROW, "&e« Página anterior"), c -> {
                page--;
                refresh();
            });
        }
        if (page < pages - 1) {
            set(53, Gui.icon(Material.ARROW, "&ePágina siguiente »"), c -> {
                page++;
                refresh();
            });
        }
    }
}
