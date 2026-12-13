package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import com.example.customtrader.TradeOffer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;

/** Elegir el color y el formato (negrita, cursiva, etc.) del nombre del item. */
public class ColorMenu extends Menu {

    private final String traderId;
    private final int index;

    public ColorMenu(CustomTraderPlugin plugin, Player player, String traderId, int index) {
        super(plugin, player, 45, "&8CustomTrader &7» &0Color y formato");
        this.traderId = traderId;
        this.index = index;
    }

    @Override
    protected void build() {
        String current = "white";
        Map<String, Object> raw = null;
        List<Map<String, Object>> list = plugin.getStore().offers(traderId);
        if (index >= 0 && index < list.size()) {
            raw = list.get(index);
            Object c = raw.get("color");
            if (c != null) current = String.valueOf(c).toLowerCase();
        }

        // Vista previa: el item con el nombre tal como va a quedar
        if (raw != null) {
            TradeOffer parsed = plugin.parseOffer(traderId, raw, false);
            if (parsed != null) {
                set(4, Gui.withLore(plugin.getTraderManager().buildResultItem(parsed),
                        List.of("", "&7Así se ve el nombre.")));
            }
        }

        // Colores. Elegir uno no cierra el menu, asi se puede combinar con el formato.
        for (int i = 0; i < Gui.COLORS.size(); i++) {
            Gui.Entry e = Gui.COLORS.get(i);
            boolean selected = e.key().equalsIgnoreCase(current);
            int slot = 10 + (i / 7) * 9 + (i % 7);
            set(slot, Gui.icon(e.icon(), (selected ? "&a✔ " : "&f") + e.label(),
                            selected ? "&7Color actual" : "&eClic para elegirlo"),
                    c -> {
                        OfferMenu.update(plugin, traderId, index, o -> o.put("color", e.key()));
                        refresh();
                    });
        }

        // Formato: cada boton prende o apaga una decoracion del nombre (clic = cambiar)
        for (int i = 0; i < Gui.DECORATIONS.size(); i++) {
            Gui.Entry e = Gui.DECORATIONS.get(i);
            boolean on = isOn(raw, e.key());
            String code = styleCode(e.key());
            // el nombre del boton usa el propio formato, menos el ofuscado (no se podria leer)
            String nameStyle = e.key().equals("obfuscated") ? "" : code;
            set(38 + i, Gui.icon(e.icon(), (on ? "&a✔ " : "&f") + nameStyle + e.label(),
                            "&7Ejemplo: &f" + code + "Texto de ejemplo",
                            "",
                            on ? "&aACTIVADO" : "&cDESACTIVADO",
                            "&eClic para cambiar"),
                    c -> {
                        OfferMenu.update(plugin, traderId, index, o -> {
                            if (on) o.remove(e.key());
                            else o.put(e.key(), true);
                        });
                        refresh();
                    });
        }

        back(36, () -> new OfferMenu(plugin, player, traderId, index));
    }

    /** Si la decoracion esta prendida en la oferta (en traders.yml esta como "bold: true", etc.). */
    static boolean isOn(Map<String, Object> raw, String key) {
        if (raw == null) return false;
        Object value = raw.get(key);
        if (value instanceof Boolean b) return b;
        return value != null && Boolean.parseBoolean(String.valueOf(value));
    }

    /** Codigo de formato de los textos del menu (&l = negrita, etc.) para mostrar un ejemplo. */
    private static String styleCode(String key) {
        return switch (key) {
            case "bold" -> "&l";
            case "italic" -> "&o";
            case "underlined" -> "&n";
            case "strikethrough" -> "&m";
            case "obfuscated" -> "&k";
            default -> "";
        };
    }
}
