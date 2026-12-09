package com.example.customtrader;

import com.example.customtrader.gui.MainMenu;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class CustomTraderCommand implements CommandExecutor, TabCompleter {

    private static final String PREFIX = "§6[CustomTrader] ";

    private final CustomTraderPlugin plugin;
    private final TraderManager traderManager;

    public CustomTraderCommand(CustomTraderPlugin plugin, TraderManager traderManager) {
        this.plugin = plugin;
        this.traderManager = traderManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player) {
                openMenu(player);
            } else {
                sendUso(sender);
            }
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "menu": {
                if (sender instanceof Player player) {
                    openMenu(player);
                } else {
                    sender.sendMessage("El menu solo se puede abrir dentro del juego.");
                }
                return true;
            }
            case "reload": {
                plugin.reloadConfig();
                plugin.getStore().reload();
                plugin.loadTraders();
                sender.sendMessage(PREFIX + "§aConfiguracion recargada (" + plugin.getTraders().size()
                        + " aldeano(s), " + plugin.getAllOffers().size() + " oferta(s)).");
                return true;
            }
            case "spawn": {
                TraderType forced = null;
                if (args.length >= 2) {
                    forced = plugin.getTraders().get(args[1].toLowerCase(Locale.ROOT));
                    if (forced == null) {
                        sender.sendMessage(PREFIX + "§cNo existe el aldeano '" + args[1] + "'. Usa /customtrader list");
                        return true;
                    }
                }
                Villager villager = traderManager.spawn(forced);
                if (villager == null) {
                    sender.sendMessage(PREFIX + "§cNo se pudo generar el aldeano (revisa la consola).");
                } else {
                    Location l = villager.getLocation();
                    // Las coordenadas solo las ve quien ejecuta el comando (admin), no el anuncio publico.
                    sender.sendMessage(PREFIX + "§aAldeano generado en X=" + l.getBlockX() + " Y=" + l.getBlockY()
                            + " Z=" + l.getBlockZ() + " §7(brilla para que lo encuentres)");
                }
                return true;
            }
            case "count": {
                sender.sendMessage(PREFIX + "§7Aldeanos activos ahora mismo: " + traderManager.countTraders());
                return true;
            }
            case "next": {
                long minutes = (traderManager.millisUntilNextSpawn() + 59_999L) / 60_000L;
                sender.sendMessage(PREFIX + "§7Proximo aldeano automatico en ~" + (minutes / 60) + " h "
                        + (minutes % 60) + " min.");
                return true;
            }
            case "where": {
                List<Villager> found = traderManager.findTraders();
                if (found.isEmpty()) {
                    sender.sendMessage(PREFIX + "§7No hay ningun aldeano activo ahora mismo (o esta en una zona descargada).");
                    return true;
                }
                for (Villager v : found) {
                    Location l = v.getLocation();
                    long remaining = traderManager.remainingMillis(v);
                    String time = remaining < 0 ? "sin limite" : ((remaining + 59_999L) / 60_000L) + " min";
                    sender.sendMessage(PREFIX + "§f" + traderManager.typeIdOf(v) + " §7en X=" + l.getBlockX()
                            + " Y=" + l.getBlockY() + " Z=" + l.getBlockZ() + " §7(se va en ~" + time + ")");
                }
                return true;
            }
            case "tp": {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Este comando solo lo puede usar un jugador dentro del juego.");
                    return true;
                }
                List<Villager> found = traderManager.findTraders();
                if (found.isEmpty()) {
                    sender.sendMessage(PREFIX + "§7No hay ningun aldeano activo ahora mismo (o esta en una zona descargada).");
                    return true;
                }
                player.teleport(found.get(0).getLocation());
                sender.sendMessage(PREFIX + "§aTeletransportado al aldeano.");
                return true;
            }
            case "clear": {
                int removed = traderManager.clearAll();
                sender.sendMessage(PREFIX + "§aAldeanos eliminados: " + removed);
                return true;
            }
            case "list": {
                if (plugin.getTraders().isEmpty()) {
                    sender.sendMessage(PREFIX + "§cNo hay aldeanos cargados (revisa config.yml).");
                    return true;
                }
                sender.sendMessage(PREFIX + "§7Aldeanos definidos:");
                for (TraderType t : plugin.getTraders().values()) {
                    sender.sendMessage("§7  - §f" + t.id + " §7(" + t.displayName + ", " + t.offers.size()
                            + " ofertas, peso " + t.weight + ")");
                }
                return true;
            }
            case "give": {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Este comando solo lo puede usar un jugador dentro del juego.");
                    return true;
                }
                List<TradeOffer> offers = plugin.getAllOffers();
                if (offers.isEmpty()) {
                    sender.sendMessage("§cNo hay ofertas cargadas (revisa config.yml).");
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(PREFIX + "§7Uso: /customtrader give <numero 1-" + offers.size() + ">");
                    for (int i = 0; i < offers.size(); i++) {
                        sender.sendMessage("§7  " + (i + 1) + ") " + offers.get(i).name);
                    }
                    return true;
                }
                try {
                    int index = Integer.parseInt(args[1]) - 1;
                    if (index < 0 || index >= offers.size()) {
                        sender.sendMessage("§cNumero fuera de rango. Usa /customtrader give sin numero para ver la lista.");
                        return true;
                    }
                    TradeOffer offer = offers.get(index);
                    player.getInventory().addItem(traderManager.buildResultItem(offer));
                    sender.sendMessage(PREFIX + "§aTe di: " + offer.name);
                } catch (NumberFormatException e) {
                    sender.sendMessage("§cEse no es un numero valido.");
                }
                return true;
            }
            default: {
                sendUso(sender);
                return true;
            }
        }
    }

    private void openMenu(Player player) {
        plugin.getStore().backupIfStale();
        new MainMenu(plugin, player).open();
    }

    private void sendUso(CommandSender sender) {
        sender.sendMessage(PREFIX + "§7Uso: /customtrader §f(sin nada = abre el menu) §7o <menu|reload|spawn [id]|count|where|tp|next|clear|list|give [numero]>");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("menu", "reload", "spawn", "count", "where", "tp", "next", "clear", "list", "give");
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("spawn")) {
            return new ArrayList<>(plugin.getTraders().keySet());
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            List<String> nums = new ArrayList<>();
            for (int i = 1; i <= plugin.getAllOffers().size(); i++) nums.add(String.valueOf(i));
            return nums;
        }
        return Collections.emptyList();
    }
}
