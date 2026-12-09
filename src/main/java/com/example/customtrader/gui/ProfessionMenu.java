package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import org.bukkit.entity.Player;

/** Elegir la profesion (el aspecto) del aldeano. */
public class ProfessionMenu extends Menu {

    private final String id;

    public ProfessionMenu(CustomTraderPlugin plugin, Player player, String id) {
        super(plugin, player, 36, "&8CustomTrader &7» &0Profesión");
        this.id = id;
    }

    @Override
    protected void build() {
        String current = plugin.getStore().str(id, "profession", "ARMORER");
        for (int i = 0; i < Gui.PROFESSIONS.size(); i++) {
            Gui.Entry e = Gui.PROFESSIONS.get(i);
            boolean selected = e.key().equalsIgnoreCase(current);
            int slot = 10 + (i / 7) * 9 + (i % 7);
            set(slot, Gui.icon(e.icon(), (selected ? "&a✔ " : "&f") + e.label(),
                            selected ? "&7Profesión actual" : "&eClic para elegirla"),
                    c -> {
                        plugin.getStore().set(id, "profession", e.key());
                        new TraderMenu(plugin, player, id).open();
                    });
        }
        back(31, () -> new TraderMenu(plugin, player, id));
    }
}
