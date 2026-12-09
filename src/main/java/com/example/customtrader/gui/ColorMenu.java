package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;

/** Elegir el color del nombre del item. */
public class ColorMenu extends Menu {

    private final String traderId;
    private final int index;

    public ColorMenu(CustomTraderPlugin plugin, Player player, String traderId, int index) {
        super(plugin, player, 45, "&8CustomTrader &7» &0Color del nombre");
        this.traderId = traderId;
        this.index = index;
    }

    @Override
    protected void build() {
        String current = "white";
        List<Map<String, Object>> list = plugin.getStore().offers(traderId);
        if (index >= 0 && index < list.size()) {
            Object c = list.get(index).get("color");
            if (c != null) current = String.valueOf(c).toLowerCase();
        }

        for (int i = 0; i < Gui.COLORS.size(); i++) {
            Gui.Entry e = Gui.COLORS.get(i);
            boolean selected = e.key().equalsIgnoreCase(current);
            int slot = 10 + (i / 7) * 9 + (i % 7);
            set(slot, Gui.icon(e.icon(), (selected ? "&a✔ " : "&f") + e.label(),
                            selected ? "&7Color actual" : "&eClic para elegirlo"),
                    c -> {
                        OfferMenu.update(plugin, traderId, index, o -> o.put("color", e.key()));
                        new OfferMenu(plugin, player, traderId, index).open();
                    });
        }

        back(40, () -> new OfferMenu(plugin, player, traderId, index));
    }
}
