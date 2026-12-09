package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import com.example.customtrader.TraderManager;
import com.example.customtrader.TraderStore;
import com.example.customtrader.TraderType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.inventory.Merchant;

import java.util.List;
import java.util.Locale;

/** Edicion de un aldeano: nombre, profesion, probabilidad, mensajes y acceso a sus ofertas. */
public class TraderMenu extends Menu {

    private final String id;

    public TraderMenu(CustomTraderPlugin plugin, Player player, String id) {
        super(plugin, player, 45, "&8CustomTrader &7» &0Editar aldeano");
        this.id = id;
    }

    @Override
    protected void build() {
        TraderStore store = plugin.getStore();
        if (!store.exists(id)) {
            set(22, Gui.icon(Material.BARRIER, "&cEste aldeano ya no existe"));
            back(40, () -> new TradersMenu(plugin, player));
            return;
        }

        String name = store.str(id, "display-name", id);
        String profession = store.str(id, "profession", "ARMORER");
        int weight = store.integer(id, "weight", 1);
        String announce = store.str(id, "announce", "");
        String despawn = store.str(id, "despawn-announce", "");
        int offerCount = store.offers(id).size();

        set(4, Gui.icon(Gui.professionIcon(profession), "&f&l" + Gui.strip(name),
                "&7ID: &f" + id, "&7Profesión: &f" + Gui.professionLabel(profession)));

        set(10, Gui.icon(Material.NAME_TAG, "&e&lNombre",
                        "&7Actual: &f" + name, "", "&eClic para cambiarlo",
                        "&7Acepta códigos de color (ampersand + letra)"),
                c -> plugin.getPrompts().ask(player,
                        "Escribe el nuevo nombre del aldeano",
                        text -> {
                            store.set(id, "display-name", text);
                            msg("&aNombre cambiado.");
                            new TraderMenu(plugin, player, id).open();
                        },
                        () -> new TraderMenu(plugin, player, id).open()));

        set(11, Gui.icon(Gui.professionIcon(profession), "&e&lProfesión",
                        "&7Actual: &f" + Gui.professionLabel(profession),
                        "&7Cambia la ropa y el aspecto del aldeano.", "", "&eClic para elegir"),
                c -> new ProfessionMenu(plugin, player, id).open());

        set(12, Gui.icon(Material.HOPPER, "&e&lProbabilidad (peso)",
                        "&7Cuando toca un aldeano se elige uno al azar.",
                        "&7Mayor peso = sale más seguido. &f0 = nunca sale.", "",
                        "&7Actual: &f&l" + weight, "",
                        "&eClic izquierdo: &f+1   &eClic derecho: &f-1"),
                c -> {
                    int next = Math.max(0, Math.min(100, weight + (c.left() ? 1 : c.right() ? -1 : 0)));
                    if (next != weight) store.set(id, "weight", next);
                    refresh();
                });

        set(14, Gui.icon(Material.WRITABLE_BOOK, "&e&lMensaje al aparecer",
                        "&7Se envía a todos en el chat (sin coordenadas).", "",
                        "&7Actual:", "&f" + (announce.isBlank() ? "(sin mensaje)" : announce), "",
                        "&eClic izquierdo: &fcambiar", "&eClic derecho: &fquitar el mensaje"),
                c -> {
                    if (c.right()) {
                        store.set(id, "announce", "");
                        refresh();
                        return;
                    }
                    plugin.getPrompts().ask(player,
                            "Escribe el mensaje que verán todos cuando aparezca",
                            text -> {
                                store.set(id, "announce", text);
                                msg("&aMensaje guardado. Así se verá:");
                                player.sendMessage(Gui.LEGACY.deserialize(text));
                                new TraderMenu(plugin, player, id).open();
                            },
                            () -> new TraderMenu(plugin, player, id).open());
                });

        set(15, Gui.icon(Material.PAPER, "&e&lMensaje al irse",
                        "&7Se envía cuando se acaba su tiempo.", "",
                        "&7Actual:", "&f" + (despawn.isBlank() ? "(sin mensaje)" : despawn), "",
                        "&eClic izquierdo: &fcambiar", "&eClic derecho: &fquitar el mensaje"),
                c -> {
                    if (c.right()) {
                        store.set(id, "despawn-announce", "");
                        refresh();
                        return;
                    }
                    plugin.getPrompts().ask(player,
                            "Escribe el mensaje que verán todos cuando se vaya",
                            text -> {
                                store.set(id, "despawn-announce", text);
                                msg("&aMensaje guardado. Así se verá:");
                                player.sendMessage(Gui.LEGACY.deserialize(text));
                                new TraderMenu(plugin, player, id).open();
                            },
                            () -> new TraderMenu(plugin, player, id).open());
                });

        set(20, Gui.icon(Material.CHEST, "&6&lOfertas (" + offerCount + ")",
                        "&7Qué vende, cuánto cuesta, encantamientos", "&7y efectos.", "", "&eClic para editar"),
                c -> new OffersMenu(plugin, player, id).open());

        set(22, Gui.icon(Material.SPYGLASS, "&b&lVer la tienda",
                        "&7Abre la tienda tal como la verá un jugador.", "",
                        "&cOjo: es una tienda real, si compras", "&cse te cobra y recibes el item.", "",
                        "&eClic para ver"),
                c -> preview());

        set(24, Gui.icon(Material.EMERALD, "&a&lProbar este aldeano",
                        "&7Genera uno ahora, de este tipo,", "&7en la zona de aparición.", "", "&eClic para generarlo"),
                c -> {
                    TraderType type = plugin.getTraders().get(id.toLowerCase(Locale.ROOT));
                    if (type == null) {
                        msg("&cEste aldeano no tiene ofertas válidas todavía.");
                        return;
                    }
                    player.closeInventory();
                    TraderManager tm = plugin.getTraderManager();
                    Villager v = tm.spawn(type);
                    if (v == null) {
                        msg("&cNo se pudo generar el aldeano (revisa la consola).");
                    } else {
                        Location l = v.getLocation();
                        msg("&aGenerado en &fX=" + l.getBlockX() + " Y=" + l.getBlockY() + " Z=" + l.getBlockZ());
                    }
                });

        set(30, Gui.icon(Material.WRITTEN_BOOK, "&f&lDuplicar",
                        "&7Crea una copia con todas sus ofertas.", "", "&eClic para duplicar"),
                c -> {
                    store.backupIfStale();
                    String copy = store.duplicate(id);
                    if (copy != null) {
                        msg("&aCopia creada.");
                        new TraderMenu(plugin, player, copy).open();
                    }
                });

        set(32, Gui.icon(Material.TNT, "&c&lBorrar aldeano",
                        "&7Elimina este aldeano y todas sus ofertas.", "", "&eClic para borrar"),
                c -> new ConfirmMenu(plugin, player, "&c¿Borrar a " + Gui.strip(name) + "?",
                        List.of("&7Se pierden sus " + offerCount + " ofertas.",
                                "&7(Hay copias de seguridad en la carpeta backups.)"),
                        () -> {
                            store.backupNow();
                            store.delete(id);
                            msg("&aAldeano borrado.");
                            new TradersMenu(plugin, player).open();
                        },
                        () -> new TraderMenu(plugin, player, id).open()).open());

        back(36, () -> new TradersMenu(plugin, player));
    }

    private void preview() {
        TraderType type = plugin.getTraders().get(id.toLowerCase(Locale.ROOT));
        if (type == null) {
            msg("&cEste aldeano no tiene ofertas válidas todavía.");
            return;
        }
        Merchant merchant = Bukkit.createMerchant(Gui.text("&8" + Gui.strip(type.displayName)));
        merchant.setRecipes(plugin.getTraderManager().buildRecipes(type));
        player.openMerchant(merchant, true);
    }
}
