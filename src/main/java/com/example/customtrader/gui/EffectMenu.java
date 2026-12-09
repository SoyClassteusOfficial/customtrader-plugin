package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;

/** Elegir el efecto infinito de una oferta. */
public class EffectMenu extends Menu {

    private final String traderId;
    private final int index;

    public EffectMenu(CustomTraderPlugin plugin, Player player, String traderId, int index) {
        super(plugin, player, 45, "&8CustomTrader &7» &0Efecto infinito");
        this.traderId = traderId;
        this.index = index;
    }

    @Override
    protected void build() {
        String current = null;
        List<Map<String, Object>> list = plugin.getStore().offers(traderId);
        if (index >= 0 && index < list.size()) {
            Object e = list.get(index).get("effect");
            if (e != null && !String.valueOf(e).isBlank()) current = String.valueOf(e).toLowerCase();
        }

        set(4, Gui.icon(Material.BREWING_STAND, "&d&lEfecto infinito",
                "&7Se activa mientras el jugador lleva", "&7la pieza puesta (casco, peto, pantalón o botas)."));

        for (int i = 0; i < Gui.EFFECTS.size(); i++) {
            Gui.Entry e = Gui.EFFECTS.get(i);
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
