package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import com.example.customtrader.EffectMode;
import com.example.customtrader.Presets;
import com.example.customtrader.TradeOffer;
import com.example.customtrader.TraderStore;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Lista de ofertas de un aldeano (el orden es el de la tienda). */
public class OffersMenu extends Menu {

    private final String id;

    public OffersMenu(CustomTraderPlugin plugin, Player player, String id) {
        super(plugin, player, 54, "&8CustomTrader &7» &0Ofertas");
        this.id = id;
    }

    @Override
    protected void build() {
        TraderStore store = plugin.getStore();
        List<Map<String, Object>> list = store.offers(id);

        if (list.isEmpty()) {
            set(22, Gui.icon(Material.BARRIER, "&cNo hay ofertas",
                    "&7Añade la primera con el botón verde de abajo.",
                    "&7Sin ofertas el aldeano no aparece."));
        }

        for (int i = 0; i < list.size() && i < 45; i++) {
            int index = i;
            TradeOffer offer = plugin.parseOffer(id, list.get(i), false);
            ItemStack icon;
            if (offer == null) {
                icon = Gui.icon(Material.BARRIER, "&c#" + (i + 1) + " Oferta con error",
                        "&7El item, la moneda o el efecto no son válidos.", "", "&eClic para arreglarla");
            } else {
                List<String> lore = new ArrayList<>();
                lore.add("");
                lore.add("&7Precio: &f" + offer.price + " " + Gui.pretty(offer.currency.name()));
                lore.add("&7Usos máximos: &f" + offer.maxUses);
                if (offer.effectKeyValue != null) {
                    lore.add("&7Efecto: &d" + Gui.effectLabel(offer.effectKeyValue) + " " + Gui.roman(offer.amplifier + 1));
                    lore.add("&7Activación: &f" + Gui.modeLabel(offer.effectMode.key)
                            + (offer.effectMode == EffectMode.COST ? " &7(bloquea &f" + offer.blockSlots + "&7)" : ""));
                }
                lore.add("");
                lore.add("&eClic para editar");
                icon = Gui.withLore(plugin.getTraderManager().buildResultItem(offer), lore);
            }
            set(i, icon, c -> new OfferMenu(plugin, player, id, index).open());
        }

        back(45, () -> new TraderMenu(plugin, player, id));

        set(49, Gui.icon(Material.EMERALD_BLOCK, "&a&lAñadir oferta",
                        "&7Crea una oferta nueva.", "",
                        "&7Si llevas un item en la mano,", "&7se usa como base (con sus encantamientos).", "",
                        "&eClic para añadir"),
                c -> {
                    store.backupIfStale();
                    List<Map<String, Object>> current = store.offers(id);
                    Map<String, Object> offer = Presets.blankOffer();
                    ItemStack hand = player.getInventory().getItemInMainHand();
                    if (!hand.getType().isAir()) {
                        OfferMenu.fillFromHand(offer, hand, true);
                    }
                    current.add(offer);
                    store.setOffers(id, current);
                    new OfferMenu(plugin, player, id, current.size() - 1).open();
                });

        if (list.size() > 45) {
            set(53, Gui.icon(Material.PAPER, "&eHay más de 45 ofertas",
                    "&7Solo se muestran las primeras 45 aquí."));
        }
    }
}
