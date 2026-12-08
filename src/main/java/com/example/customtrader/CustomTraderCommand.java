package com.example.customtrader;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CustomTraderCommand implements CommandExecutor, TabCompleter {

    private final CustomTraderPlugin plugin;
    private final TraderManager traderManager;

    public CustomTraderCommand(CustomTraderPlugin plugin, TraderManager traderManager) {
        this.plugin = plugin;
        this.traderManager = traderManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendUso(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload": {
                plugin.reloadConfig();
                plugin.loadTrades();
                sender.sendMessage("§6[CustomTrader] §aConfiguracion recargada (" + plugin.getTrades().size() + " ofertas).");
                return true;
            }
            case "spawn": {
                traderManager.forceSpawn();
                sender.sendMessage("§6[CustomTrader] §aIntento de spawn forzado dentro de la zona configurada.");
                return true;
            }
            case "count": {
                sender.sendMessage("§6[CustomTrader] §7Aldeanos activos ahora mismo: " + traderManager.countTraders());
                return true;
            }
            case "give": {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Este comando solo lo puede usar un jugador dentro del juego.");
                    return true;
                }
                if (plugin.getTrades().isEmpty()) {
                    sender.sendMessage("§cNo hay ofertas cargadas (revisa config.yml).");
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage("§6[CustomTrader] §7Uso: /customtrader give <numero 1-" + plugin.getTrades().size() + ">");
                    listarOfertas(sender);
                    return true;
                }
                try {
                    int index = Integer.parseInt(args[1]) - 1;
                    if (index < 0 || index >= plugin.getTrades().size()) {
                        sender.sendMessage("§cNumero fuera de rango. Usa /customtrader give sin numero para ver la lista.");
                        return true;
                    }
                    TradeOffer offer = plugin.getTrades().get(index);
                    player.getInventory().addItem(traderManager.buildResultItem(offer));
                    sender.sendMessage("§6[CustomTrader] §aTe di: " + offer.name
                            + " §7(equipatela y fijate si aparece el efecto infinito)");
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

    private void listarOfertas(CommandSender sender) {
        List<TradeOffer> trades = plugin.getTrades();
        for (int i = 0; i < trades.size(); i++) {
            sender.sendMessage("§7  " + (i + 1) + ") " + trades.get(i).name);
        }
    }

    private void sendUso(CommandSender sender) {
        sender.sendMessage("§6[CustomTrader] §7Uso: /customtrader <reload|spawn|count|give [numero]>");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("reload", "spawn", "count", "give");
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            List<String> nums = new ArrayList<>();
            for (int i = 1; i <= plugin.getTrades().size(); i++) nums.add(String.valueOf(i));
            return nums;
        }
        return Collections.emptyList();
    }
}
