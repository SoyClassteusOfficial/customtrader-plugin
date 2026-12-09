package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import com.example.customtrader.TraderManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;

import java.util.List;

/** Pantalla de inicio: estado, accesos y botones de prueba. */
public class MainMenu extends Menu {

    public MainMenu(CustomTraderPlugin plugin, Player player) {
        super(plugin, player, 45, "&8CustomTrader &7» &0Panel de control");
    }

    @Override
    protected void build() {
        TraderManager tm = plugin.getTraderManager();
        long minutes = (tm.millisUntilNextSpawn() + 59_999L) / 60_000L;
        int active = tm.countTraders();

        set(4, Gui.icon(Material.CLOCK, "&e&lEstado",
                "&7Próximo aldeano en: &f" + (minutes / 60) + " h " + (minutes % 60) + " min",
                "&7Aldeanos activos ahora: &f" + active,
                "&7Tipos de aldeano creados: &f" + plugin.getTraders().size()));

        set(20, Gui.icon(Material.VILLAGER_SPAWN_EGG, "&a&lAldeanos",
                        "&7Crea y edita tus aldeanos:", "&7nombre, mensajes, ofertas y precios.", "", "&eClic para abrir"),
                c -> new TradersMenu(plugin, player).open());

        set(22, Gui.icon(Material.COMPARATOR, "&b&lAjustes generales",
                        "&7Cada cuánto aparecen, cuánto duran,", "&7la zona, avisos y extras.", "", "&eClic para abrir"),
                c -> new SettingsMenu(plugin, player).open());

        set(24, Gui.icon(Material.EMERALD, "&6&lGenerar un aldeano ahora",
                        "&7Aparece uno al azar en la zona", "&7sin esperar el temporizador.", "",
                        "&eClic para generarlo"),
                c -> {
                    player.closeInventory();
                    Villager v = tm.spawn(null);
                    if (v == null) {
                        msg("&cNo se pudo generar el aldeano (revisa la consola del servidor).");
                    } else {
                        Location l = v.getLocation();
                        msg("&aAldeano generado en &fX=" + l.getBlockX() + " Y=" + l.getBlockY() + " Z=" + l.getBlockZ()
                                + " &7(brilla para que lo encuentres)");
                    }
                });

        set(29, Gui.icon(Material.ENDER_PEARL, "&d&lIr al aldeano",
                        "&7Te teletransporta al aldeano activo.", "", "&eClic para ir"),
                c -> {
                    player.closeInventory();
                    List<Villager> found = tm.findTraders();
                    if (found.isEmpty()) {
                        msg("&7No hay ningún aldeano activo ahora mismo.");
                    } else {
                        player.teleport(found.get(0).getLocation());
                        msg("&aTeletransportado al aldeano.");
                    }
                });

        set(31, Gui.icon(Material.COMPASS, "&b&l¿Dónde está?",
                        "&7Muestra en el chat las coordenadas", "&7y el tiempo que le queda (solo tú lo ves).", "",
                        "&eClic para ver"),
                c -> {
                    player.closeInventory();
                    List<Villager> found = tm.findTraders();
                    if (found.isEmpty()) {
                        msg("&7No hay ningún aldeano activo ahora mismo.");
                        return;
                    }
                    for (Villager v : found) {
                        Location l = v.getLocation();
                        long remaining = tm.remainingMillis(v);
                        String time = remaining < 0 ? "sin límite" : ((remaining + 59_999L) / 60_000L) + " min";
                        msg("&f" + tm.typeIdOf(v) + " &7en X=" + l.getBlockX() + " Y=" + l.getBlockY()
                                + " Z=" + l.getBlockZ() + " &7(se va en ~" + time + ")");
                    }
                });

        set(33, Gui.icon(Material.TNT, "&c&lQuitar aldeanos activos",
                        "&7Elimina ahora los aldeanos que", "&7estén en el mundo.", "", "&eClic para quitarlos"),
                c -> new ConfirmMenu(plugin, player, "&c¿Quitar todos los aldeanos activos?",
                        List.of("&7Desaparecen ya, sin esperar su tiempo."),
                        () -> {
                            int n = tm.clearAll();
                            new MainMenu(plugin, player).open();
                            msg("&aAldeanos eliminados: &f" + n);
                        },
                        () -> new MainMenu(plugin, player).open()).open());

        set(36, Gui.icon(Material.BOOK, "&e&lGuía rápida",
                "&7• Todo se guarda solo y se aplica al instante.",
                "&7• Para vender un item con sus encantamientos:",
                "&7  sostenlo en la mano &fantes&7 de abrir el menú",
                "&7  y usa el botón &fItem que vende&7.",
                "&7• Los textos se escriben en el chat (solo tú los ves).",
                "&7• Se hacen copias de seguridad en",
                "&f  plugins/CustomTrader/backups"));

        set(44, Gui.icon(Material.OAK_DOOR, "&7Cerrar"), c -> player.closeInventory());
    }
}
