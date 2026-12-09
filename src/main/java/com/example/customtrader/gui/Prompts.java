package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Pide un texto al jugador por el chat (un inventario no tiene cajas de texto).
 * Lo que escriba no se muestra a los demas jugadores. "cancelar" vuelve atras.
 */
public class Prompts implements Listener {

    private record Prompt(Consumer<String> onText, Runnable onCancel) {}

    private final CustomTraderPlugin plugin;
    private final Map<UUID, Prompt> pending = new ConcurrentHashMap<>();

    public Prompts(CustomTraderPlugin plugin) {
        this.plugin = plugin;
    }

    public void ask(Player player, String question, Consumer<String> onText, Runnable onCancel) {
        player.closeInventory();
        pending.put(player.getUniqueId(), new Prompt(onText, onCancel));
        player.sendMessage(Gui.LEGACY.deserialize("&8&m                                                  "));
        player.sendMessage(Gui.LEGACY.deserialize("&6[CustomTrader] &e" + question));
        player.sendMessage(Gui.LEGACY.deserialize("&7Escríbelo en el chat (solo lo verás tú). Escribe &ccancelar &7para volver."));
        player.sendMessage(Gui.LEGACY.deserialize("&8&m                                                  "));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncChatEvent event) {
        Prompt prompt = pending.remove(event.getPlayer().getUniqueId());
        if (prompt == null) return;

        event.setCancelled(true);
        String text = PlainTextComponentSerializer.plainText().serialize(event.message()).trim();

        // El chat llega en otro hilo: volvemos al hilo principal antes de tocar nada.
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (text.isEmpty() || text.equalsIgnoreCase("cancelar")) {
                prompt.onCancel().run();
            } else {
                prompt.onText().accept(text);
            }
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        pending.remove(event.getPlayer().getUniqueId());
    }
}
