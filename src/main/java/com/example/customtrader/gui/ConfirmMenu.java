package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

/** Pregunta "¿seguro?" antes de borrar algo. */
public class ConfirmMenu extends Menu {

    private final String question;
    private final List<String> details;
    private final Runnable onYes;
    private final Runnable onNo;

    public ConfirmMenu(CustomTraderPlugin plugin, Player player, String question, List<String> details,
                       Runnable onYes, Runnable onNo) {
        super(plugin, player, 27, "&8CustomTrader &7» &0Confirmar");
        this.question = question;
        this.details = details;
        this.onYes = onYes;
        this.onNo = onNo;
    }

    @Override
    protected void build() {
        set(13, Gui.icon(Material.PAPER, question, details));
        set(11, Gui.icon(Material.LIME_CONCRETE, "&a&lSí, confirmar", "&7Esta acción no se puede deshacer."),
                c -> onYes.run());
        set(15, Gui.icon(Material.RED_CONCRETE, "&c&lCancelar", "&7No cambiar nada."), c -> onNo.run());
    }
}
