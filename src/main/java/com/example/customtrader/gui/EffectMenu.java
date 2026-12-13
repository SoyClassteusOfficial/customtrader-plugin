package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Elegir el efecto infinito de una oferta (con buscador). */
public class EffectMenu extends Menu {

    /** Resultados que entran en pantalla: 3 filas de 7. */
    private static final int MAX_SHOWN = 21;

    private final String traderId;
    private final int index;
    /** lo que se busco; vacio = la lista basica */
    private final String filter;

    public EffectMenu(CustomTraderPlugin plugin, Player player, String traderId, int index) {
        this(plugin, player, traderId, index, "");
    }

    public EffectMenu(CustomTraderPlugin plugin, Player player, String traderId, int index, String filter) {
        super(plugin, player, 45, "&8CustomTrader &7» &0Efecto infinito");
        this.traderId = traderId;
        this.index = index;
        this.filter = filter == null ? "" : filter.trim();
    }

    @Override
    protected void build() {
        String current = null;
        List<Map<String, Object>> list = plugin.getStore().offers(traderId);
        if (index >= 0 && index < list.size()) {
            Object e = list.get(index).get("effect");
            if (e != null && !String.valueOf(e).isBlank()) current = String.valueOf(e).toLowerCase();
        }

        // Sin busqueda: la lista basica. Con busqueda: todos los efectos del juego que coincidan.
        List<Gui.Entry> shown = new ArrayList<>();
        int total;
        if (filter.isEmpty()) {
            shown.addAll(Gui.EFFECTS);
            total = shown.size();
        } else {
            List<PotionEffectType> found = SearchDict.effects(filter);
            total = found.size();
            for (PotionEffectType type : found) {
                if (shown.size() >= MAX_SHOWN) break;
                String key = type.getKey().getKey();
                Gui.Entry known = Gui.find(Gui.EFFECTS, key);
                shown.add(known != null ? known : new Gui.Entry(key, Gui.effectLabel(key), Material.GLASS_BOTTLE));
            }
        }

        List<String> header = new ArrayList<>();
        header.add("&7Cuándo se activa depende del tipo de");
        header.add("&7activación que elijas en la oferta.");
        if (total > shown.size()) {
            header.add("");
            header.add("&7Mostrando &f" + shown.size() + " &7de &f" + total + "&7: afina la búsqueda.");
        }
        set(4, Gui.icon(Material.BREWING_STAND, "&d&lEfecto infinito", header));

        for (int i = 0; i < shown.size(); i++) {
            Gui.Entry e = shown.get(i);
            boolean selected = e.key().equalsIgnoreCase(current);
            int slot = 10 + (i / 7) * 9 + (i % 7);
            set(slot, Gui.icon(e.icon(), (selected ? "&a✔ " : "&f") + e.label(),
                            selected ? "&7Efecto actual" : "&eClic para elegirlo"),
                    c -> {
                        OfferMenu.update(plugin, traderId, index, o -> {
                            o.put("effect", e.key());
                            o.putIfAbsent("amplifier", 0);
                        });
                        new OfferMenu(plugin, player, traderId, index).open();
                    });
        }

        if (shown.isEmpty()) {
            set(22, Gui.icon(Material.BARRIER, "&cSin resultados",
                    "&7Ningún efecto coincide con", "&f" + Gui.cut(filter, 30)));
        }

        // Buscador: abre un yunque para escribir
        List<String> searchLore = new ArrayList<>();
        searchLore.add("&7Escribe parte del nombre, en español");
        searchLore.add("&7o en inglés. Ej: &ffuerza&7, &fveneno&7, &fspeed");
        searchLore.add("");
        if (!filter.isEmpty()) {
            searchLore.add("&7Búsqueda: &f" + Gui.cut(filter, 24));
            searchLore.add("&7Resultados: &f" + total);
            searchLore.add("");
        }
        searchLore.add("&eClic para buscar");
        set(38, Gui.icon(Material.COMPASS, "&b&lBuscar efecto", searchLore), c ->
                plugin.getAnvilSearch().ask(player, "&8Buscar efecto", filter,
                        text -> new EffectMenu(plugin, player, traderId, index, text).open(),
                        () -> new EffectMenu(plugin, player, traderId, index, filter).open()));

        if (!filter.isEmpty()) {
            set(42, Gui.icon(Material.REDSTONE, "&c&lQuitar búsqueda", "&7Vuelve a la lista básica."),
                    c -> new EffectMenu(plugin, player, traderId, index).open());
        }

        set(40, Gui.icon(Material.BARRIER, "&c&lSin efecto",
                        "&7La oferta vende solo el item,", "&7sin efecto de poción."),
                c -> {
                    OfferMenu.update(plugin, traderId, index, o -> {
                        o.remove("effect");
                        o.remove("amplifier");
                    });
                    new OfferMenu(plugin, player, traderId, index).open();
                });

        back(36, () -> new OfferMenu(plugin, player, traderId, index));
    }
}
