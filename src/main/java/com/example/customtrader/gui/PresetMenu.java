package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import com.example.customtrader.Presets;
import com.example.customtrader.TraderStore;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/** Elegir una plantilla para crear un aldeano nuevo. */
public class PresetMenu extends Menu {

    public PresetMenu(CustomTraderPlugin plugin, Player player) {
        super(plugin, player, 27, "&8CustomTrader &7» &0Crear aldeano");
    }

    @Override
    protected void build() {
        int[] slots = {10, 12, 14, 16};
        for (int i = 0; i < Presets.LIST.size() && i < slots.length; i++) {
            Presets.Info info = Presets.LIST.get(i);
            List<String> lore = new ArrayList<>();
            lore.add("&7" + info.description());
            lore.add("");
            lore.add("&eClic para crearlo con esta plantilla");
            lore.add("&7(después puedes cambiarlo todo)");
            set(slots[i], Gui.icon(info.icon(), info.label(), lore), c -> create(info.key()));
        }
        back(22, () -> new TradersMenu(plugin, player));
    }

    private void create(String presetKey) {
        plugin.getPrompts().ask(player,
                "Escribe el nombre del nuevo aldeano (ejemplo: Mago Oscuro)",
                text -> {
                    TraderStore store = plugin.getStore();
                    store.backupIfStale();
                    String id = store.uniqueId(TraderStore.slug(text));
                    store.create(id, text, presetKey);
                    msg("&aAldeano creado. Ahora puedes editarlo.");
                    new TraderMenu(plugin, player, id).open();
                },
                () -> new PresetMenu(plugin, player).open());
    }
}
