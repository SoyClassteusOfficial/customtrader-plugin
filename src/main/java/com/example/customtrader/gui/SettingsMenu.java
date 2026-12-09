package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

/** Ajustes generales: tiempos, zona y extras. Se guardan en config.yml. */
public class SettingsMenu extends Menu {

    public SettingsMenu(CustomTraderPlugin plugin, Player player) {
        super(plugin, player, 45, "&8CustomTrader &7» &0Ajustes generales");
    }

    @Override
    protected void build() {
        int half = plugin.getConfig().getInt("spawn.half-size", 500);

        set(1, Gui.icon(Material.PAPER, "&e&lTiempos y cantidad"));
        numberSetting(10, Material.CLOCK, "&e&lCada cuánto aparece", "spawn.interval-minutes", 120,
                5, 30, 1, 10080, "min",
                () -> plugin.getTraderManager().scheduleNext(),
                List.of("&7Minutos entre un aldeano y el siguiente,", "&7contados desde que el servidor se enciende.",
                        "&7(120 = 2 horas). Al cambiarlo se reinicia la cuenta."));

        numberSetting(11, Material.REPEATER, "&e&lCuánto dura", "spawn.lifetime-minutes", 20,
                1, 5, 0, 1440, "min", null,
                List.of("&7Minutos que el aldeano se queda", "&7antes de irse. &f0 = nunca se va."));

        numberSetting(12, Material.VILLAGER_SPAWN_EGG, "&e&lMáximo a la vez", "spawn.max-traders", 1,
                1, 1, 1, 10, "", null,
                List.of("&7Si ya hay esta cantidad, no sale otro", "&7hasta que se vaya alguno."));

        set(19, Gui.icon(Material.PAPER, "&e&lZona de aparición"));
        numberSetting(14, Material.MAP, "&e&lTamaño de la zona", "spawn.half-size", 500,
                50, 250, 10, 5000, "bloques", null,
                List.of("&7Distancia desde el centro hacia cada lado.",
                        "&7Zona actual: &f" + (half * 2) + " x " + (half * 2) + " bloques"));

        String world = plugin.getConfig().getString("spawn.world", "world");
        int cx = plugin.getConfig().getInt("spawn.center-x", 0);
        int cz = plugin.getConfig().getInt("spawn.center-z", 0);
        set(15, Gui.icon(Material.COMPASS, "&e&lCentro de la zona",
                        "&7Mundo: &f" + world, "&7X: &f" + cx + "   &7Z: &f" + cz, "",
                        "&eClic: &fusar mi posición actual", "&7(párate en el spawn antes de pulsar)"),
                c -> {
                    Location l = player.getLocation();
                    plugin.saveSetting("spawn.world", l.getWorld().getName());
                    plugin.saveSetting("spawn.center-x", l.getBlockX());
                    plugin.saveSetting("spawn.center-z", l.getBlockZ());
                    refresh();
                });

        set(28, Gui.icon(Material.PAPER, "&e&lAvisos y extras"));
        toggleSetting(29, "Brillo (glowing)", "spawn.glowing", true,
                List.of("&7El aldeano brilla y se ve", "&7a través de las paredes."));
        toggleSetting(30, "Barra de tiempo", "extras.bossbar", true,
                List.of("&7Barra arriba de la pantalla con", "&7el tiempo que le queda al aldeano."));
        toggleSetting(31, "Sonido de campana", "extras.sound", true,
                List.of("&7Suena una campana a todos", "&7cuando aparece."));
        toggleSetting(32, "Título en pantalla", "extras.title", true,
                List.of("&7Muestra el nombre del aldeano", "&7en grande a todos los jugadores."));
        toggleSetting(33, "Relámpago al aparecer", "extras.lightning", false,
                List.of("&7Un rayo sin daño donde aparece.", "&cDa una pista de dónde está."));
        toggleSetting(34, "Invulnerable", "extras.invulnerable", true,
                List.of("&7Nadie puede matarlo antes de", "&7que se vaya (ni zombies)."));

        back(40, () -> new MainMenu(plugin, player));
    }
}
