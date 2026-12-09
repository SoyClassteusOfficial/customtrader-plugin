package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import com.example.customtrader.TraderStore;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

/** Lista de aldeanos creados. */
public class TradersMenu extends Menu {

    public TradersMenu(CustomTraderPlugin plugin, Player player) {
        super(plugin, player, 54, "&8CustomTrader &7» &0Aldeanos");
    }

    @Override
    protected void build() {
        TraderStore store = plugin.getStore();
        List<String> ids = store.ids();

        if (ids.isEmpty()) {
            set(22, Gui.icon(Material.BARRIER, "&cNo tienes aldeanos",
                    "&7Crea el primero con el botón verde de abajo."));
        }

        for (int i = 0; i < ids.size() && i < 45; i++) {
            String id = ids.get(i);
            String name = store.str(id, "display-name", id);
            set(i, Gui.icon(Gui.professionIcon(store.str(id, "profession", "ARMORER")),
                            "&f&l" + Gui.strip(name),
                            "&7ID: &f" + id,
                            "&7Probabilidad (peso): &f" + store.integer(id, "weight", 1),
                            "&7Ofertas: &f" + store.offers(id).size(),
                            "",
                            "&7Aviso al aparecer:",
                            "&f" + Gui.cut(store.str(id, "announce", ""), 38),
                            "",
                            "&eClic para editar"),
                    c -> new TraderMenu(plugin, player, id).open());
        }

        back(45, () -> new MainMenu(plugin, player));
        set(49, Gui.icon(Material.EMERALD_BLOCK, "&a&lCrear aldeano nuevo",
                        "&7Elige una plantilla y ponle nombre.", "", "&eClic para crear"),
                c -> new PresetMenu(plugin, player).open());
    }
}
