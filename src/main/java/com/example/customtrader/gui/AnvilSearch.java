package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.view.AnvilView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Pide un texto abriendo un yunque. El juego no tiene un campo de texto dentro de
 * las ventanas tipo cofre, pero el yunque trae uno nativo (la cajita de "renombrar").
 * Aca no se renombra nada: se lee lo que escribe el jugador y se usa como busqueda.
 *
 * El jugador escribe en la cajita y toca el resultado (el item de la derecha).
 * Si cierra la ventana con Esc, se cancela.
 */
public class AnvilSearch implements Listener {

    /** slot del resultado en el yunque (los de entrada son el 0 y el 1) */
    private static final int RESULT_SLOT = 2;

    /** Una busqueda en curso: que hacer con el texto y que hacer si se cancela. */
    private static final class Session {
        final AnvilView view;
        final String initial;
        final Consumer<String> onText;
        final Runnable onCancel;
        /** el texto confirmado al tocar el resultado; null = se cerro sin confirmar */
        String chosen;

        Session(AnvilView view, String initial, Consumer<String> onText, Runnable onCancel) {
            this.view = view;
            this.initial = initial;
            this.onText = onText;
            this.onCancel = onCancel;
        }
    }

    private final CustomTraderPlugin plugin;
    private final Map<UUID, Session> pending = new HashMap<>();

    public AnvilSearch(CustomTraderPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Abre el yunque. "initial" es el texto que aparece escrito al abrir (la busqueda
     * actual). onText recibe lo que escribio el jugador (vacio = sin filtro) y onCancel
     * se llama si cierra la ventana sin confirmar. Los dos corren un tick despues del cierre.
     */
    public void ask(Player player, String title, String initial,
                    Consumer<String> onText, Runnable onCancel) {
        String start = initial == null ? "" : initial.trim();

        // se cierra lo que tenga abierto antes de registrar la busqueda
        player.closeInventory();

        AnvilView view = MenuType.ANVIL.builder()
                .title(Gui.text(title))
                .checkReachable(false)
                .build(player);

        pending.put(player.getUniqueId(), new Session(view, start, onText, onCancel));
        view.getTopInventory().setItem(0, labelItem(start.isEmpty() ? " " : start));
        player.openInventory(view);
    }

    /** Cierra los yunques que haya abiertos (al apagar el plugin). */
    public void closeAll() {
        List<Session> sessions = new ArrayList<>(pending.values());
        pending.clear();
        for (Session session : sessions) {
            session.view.getTopInventory().clear();
            session.view.getPlayer().closeInventory();
        }
    }

    // ------------------------------------------------------------------
    // Items de la ventana
    // ------------------------------------------------------------------

    /** El item de la entrada: su nombre es lo que aparece escrito en la cajita al abrir. */
    private ItemStack labelItem(String text) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(text));
        meta.lore(List.of(
                Gui.text("&7Escribe arriba lo que buscas"),
                Gui.text("&7y toca el resultado de la derecha.")));
        item.setItemMeta(meta);
        return item;
    }

    /** El resultado: muestra lo que se va a buscar. */
    private ItemStack resultItem(String text) {
        if (text.isEmpty()) {
            return Gui.icon(Material.PAPER, "&fSin filtro", "&7Toca para ver todo.");
        }
        return Gui.icon(Material.PAPER, "&f" + Gui.cut(text, 40), "&aToca para buscar.");
    }

    /** Lo que hay escrito en la cajita; si el jugador todavia no toco nada, el texto inicial. */
    private String currentText(Session session, AnvilView view) {
        String text = view.getRenameText();
        return (text == null ? session.initial : text).trim();
    }

    // ------------------------------------------------------------------
    // Eventos
    // ------------------------------------------------------------------

    /** Cada vez que se escribe algo, el resultado pasa a mostrar ese texto (y sin costo de niveles). */
    @EventHandler
    public void onPrepare(PrepareAnvilEvent event) {
        Session session = pending.get(event.getView().getPlayer().getUniqueId());
        if (session == null) return;

        event.getView().setRepairCost(0);
        event.setResult(resultItem(currentText(session, event.getView())));
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView() instanceof AnvilView view)) return;
        Session session = pending.get(event.getWhoClicked().getUniqueId());
        if (session == null) return;

        // en esta ventana no se puede mover nada
        event.setCancelled(true);

        if (event.getRawSlot() == RESULT_SLOT) {
            session.chosen = currentText(session, view);
            event.getWhoClicked().closeInventory();
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView() instanceof AnvilView && pending.containsKey(event.getWhoClicked().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getView() instanceof AnvilView)) return;
        Session session = pending.remove(event.getPlayer().getUniqueId());
        if (session == null) return;

        // lo que quedo en el yunque no se le devuelve al jugador
        event.getInventory().clear();

        // el menu siguiente se abre un tick despues: no se puede abrir uno en pleno cierre
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (session.chosen != null) session.onText.accept(session.chosen);
            else session.onCancel.run();
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Session session = pending.remove(event.getPlayer().getUniqueId());
        if (session != null) {
            session.view.getTopInventory().clear();
        }
    }
}
