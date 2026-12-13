package com.example.customtrader.gui;

import com.example.customtrader.CustomTraderPlugin;
import com.example.customtrader.EffectMode;
import com.example.customtrader.TradeOffer;
import com.example.customtrader.TraderType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/** Editor de una oferta: item, nombre, color y formato, cantidad, encantamientos, efecto y su activacion, precio y usos. */
public class OfferMenu extends Menu {

    private final String traderId;
    private int index;

    public OfferMenu(CustomTraderPlugin plugin, Player player, String traderId, int index) {
        super(plugin, player, 54, "&8CustomTrader &7» &0Editar oferta");
        this.traderId = traderId;
        this.index = index;
    }

    // ------------------------------------------------------------------
    // Utilidades compartidas con los submenus (efecto, encantamientos, color)
    // ------------------------------------------------------------------

    /** Aplica un cambio a la oferta indicada y lo guarda. Devuelve false si la oferta ya no existe. */
    public static boolean update(CustomTraderPlugin plugin, String traderId, int index,
                                 Consumer<Map<String, Object>> change) {
        List<Map<String, Object>> list = plugin.getStore().offers(traderId);
        if (index < 0 || index >= list.size()) return false;
        change.accept(list.get(index));
        plugin.getStore().setOffers(traderId, list);
        return true;
    }

    /** Copia material, cantidad, nombre y encantamientos del item de la mano a la oferta. */
    public static void fillFromHand(Map<String, Object> offer, ItemStack hand, boolean forceName) {
        offer.put("material", hand.getType().name());
        offer.put("amount", Math.max(1, Math.min(64, hand.getAmount())));

        ItemMeta meta = hand.getItemMeta();
        Map<String, Object> enchants = new LinkedHashMap<>();
        if (meta != null) {
            if (meta.hasDisplayName()) {
                Component custom = meta.displayName();
                offer.put("name", PlainTextComponentSerializer.plainText().serialize(custom));
            } else if (forceName) {
                offer.put("name", Gui.pretty(hand.getType().name()));
            }
            for (Map.Entry<Enchantment, Integer> e : meta.getEnchants().entrySet()) {
                enchants.put(e.getKey().getKey().getKey(), e.getValue());
            }
        } else if (forceName) {
            offer.put("name", Gui.pretty(hand.getType().name()));
        }
        if (enchants.isEmpty()) {
            offer.remove("enchantments");
        } else {
            offer.put("enchantments", enchants);
        }
    }

    private static String str(Map<String, Object> m, String key, String def) {
        Object v = m.get(key);
        return v == null ? def : String.valueOf(v);
    }

    private static int num(Map<String, Object> m, String key, int def) {
        Object v = m.get(key);
        if (v instanceof Number n) return n.intValue();
        if (v == null) return def;
        try {
            return Integer.parseInt(String.valueOf(v));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static boolean isWearable(String materialName) {
        String n = materialName.toUpperCase(Locale.ROOT);
        return n.endsWith("_HELMET") || n.endsWith("_CHESTPLATE") || n.endsWith("_LEGGINGS")
                || n.endsWith("_BOOTS") || n.equals("ELYTRA") || n.equals("CARVED_PUMPKIN")
                || n.endsWith("_HEAD") || n.endsWith("_SKULL");
    }

    /** Explicacion corta de cada tipo de activacion (para el tooltip del boton). */
    private static List<String> modeHelp(EffectMode mode) {
        return switch (mode) {
            case ARMOR -> List.of("&7Solo con la pieza puesta", "&7(casco, peto, pantalón o botas).");
            case PASSIVE -> List.of("&7Con solo llevarlo encima: inventario,", "&7barra rápida o mano secundaria.");
            case HELD -> List.of("&7Solo en la barra rápida (las 9 casillas)", "&7o en la mano secundaria.");
            case COST -> List.of("&7Como Pasivo, pero llena slots del", "&7inventario con barreras (lo que haya",
                    "&7ahí se tira al piso).");
        };
    }

    private static Material parseMaterial(String name) {
        Material m = Material.matchMaterial(name);
        return (m == null || m.isAir() || !m.isItem()) ? null : m;
    }

    private void edit(Consumer<Map<String, Object>> change) {
        update(plugin, traderId, index, change);
        refresh();
    }

    private void adjust(int slot, Material icon, String name, String key, int def, int step, int bigStep,
                        int min, int max, int current, List<String> help, int stackAmount) {
        List<String> lore = new ArrayList<>(help);
        lore.add("");
        lore.add("&7Actual: &f&l" + current);
        lore.add("");
        lore.add("&eClic izquierdo: &f+" + step + "   &eClic derecho: &f-" + step);
        lore.add("&eShift + clic: &f±" + bigStep);
        ItemStack item = Gui.icon(icon, name, lore);
        if (stackAmount > 0) item.setAmount(Math.max(1, Math.min(64, stackAmount)));
        set(slot, item, c -> {
            int delta = c.shift() ? bigStep : step;
            int raw = c.left() ? current + delta : c.right() ? current - delta : current;
            int next = Math.max(min, Math.min(max, raw));
            if (next != current) edit(m -> m.put(key, next));
            else refresh();
        });
    }

    // ------------------------------------------------------------------
    // Pantalla
    // ------------------------------------------------------------------

    @Override
    protected void build() {
        List<Map<String, Object>> list = plugin.getStore().offers(traderId);
        if (index < 0 || index >= list.size()) {
            set(22, Gui.icon(Material.BARRIER, "&cEsta oferta ya no existe"));
            back(45, () -> new OffersMenu(plugin, player, traderId));
            return;
        }
        Map<String, Object> raw = list.get(index);

        String name = str(raw, "name", "Item Especial");
        String color = str(raw, "color", "white");
        String matName = str(raw, "material", "DIAMOND_CHESTPLATE");
        int amount = Math.max(1, Math.min(64, num(raw, "amount", 1)));
        String effect = raw.get("effect") == null || str(raw, "effect", "").isBlank()
                ? null : str(raw, "effect", "").toLowerCase(Locale.ROOT);
        int amplifier = Math.max(0, num(raw, "amplifier", 0));
        String currencyName = str(raw, "currency", "EMERALD");
        int price = Math.max(1, Math.min(64, num(raw, "price", num(raw, "price-emeralds", 32))));
        int maxUses = Math.max(1, num(raw, "max-uses", 5));
        EffectMode mode = EffectMode.fromKey(str(raw, "effect-mode", "armor"));
        int blockSlots = Math.max(1, Math.min(TradeOffer.MAX_BLOCK_SLOTS, num(raw, "block-slots", 1)));

        Material material = parseMaterial(matName);
        Material currency = parseMaterial(currencyName);

        // Resumen de encantamientos
        List<String> enchantLines = new ArrayList<>();
        Object rawEnchants = raw.get("enchantments");
        if (rawEnchants instanceof Map<?, ?> em) {
            for (Map.Entry<?, ?> e : em.entrySet()) {
                int lvl = e.getValue() instanceof Number n ? n.intValue() : 0;
                if (lvl > 0) {
                    enchantLines.add("&7• &f" + Gui.enchantName(String.valueOf(e.getKey())) + " " + Gui.roman(lvl));
                }
            }
        }

        // Vista previa del resultado (arriba al centro)
        TradeOffer parsed = plugin.parseOffer(traderId, raw, false);
        if (parsed != null) {
            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add("&7Precio: &f" + price + " " + Gui.pretty(parsed.currency.name()));
            lore.add("&7Usos máximos: &f" + maxUses);
            if (effect != null) {
                lore.add("&7Efecto: &d" + Gui.effectLabel(effect) + " " + Gui.roman(amplifier + 1));
                lore.add("&7Activación: &f" + Gui.modeLabel(mode.key)
                        + (mode == EffectMode.COST ? " &7(bloquea &f" + blockSlots + "&7)" : ""));
            }
            set(4, Gui.withLore(plugin.getTraderManager().buildResultItem(parsed), lore));
        } else {
            set(4, Gui.icon(Material.BARRIER, "&cOferta con error",
                    "&7Revisa el item, la moneda y el efecto."));
        }

        // Fila 1: el item
        set(10, Gui.icon(material, "&e&lItem que vende",
                        "&7Item: &f" + matName + (material == null ? " &c(no válido)" : ""), "",
                        "&eClic izquierdo: &fusar el item de mi mano",
                        "&7(copia también su nombre y encantamientos)",
                        "&eClic derecho: &fescribir el nombre del item"),
                c -> {
                    if (c.right()) {
                        plugin.getPrompts().ask(player,
                                "Escribe el nombre del item en inglés (ejemplo: DIAMOND_SWORD o golden apple)",
                                text -> {
                                    Material m = parseMaterial(text.trim().toUpperCase(Locale.ROOT).replace(' ', '_'));
                                    if (m == null) {
                                        msg("&cNo existe un item llamado '" + text + "'.");
                                    } else {
                                        update(plugin, traderId, index, o -> o.put("material", m.name()));
                                    }
                                    new OfferMenu(plugin, player, traderId, index).open();
                                },
                                () -> new OfferMenu(plugin, player, traderId, index).open());
                        return;
                    }
                    ItemStack hand = player.getInventory().getItemInMainHand();
                    if (hand.getType().isAir()) {
                        msg("&cTienes que sostener un item en la mano antes de abrir el menú.");
                        return;
                    }
                    edit(o -> fillFromHand(o, hand, false));
                });

        set(11, Gui.icon(Material.NAME_TAG, "&e&lNombre del item",
                        "&7Actual: &f" + name, "", "&eClic para cambiarlo"),
                c -> plugin.getPrompts().ask(player, "Escribe el nuevo nombre del item",
                        text -> {
                            update(plugin, traderId, index, o -> o.put("name", text));
                            new OfferMenu(plugin, player, traderId, index).open();
                        },
                        () -> new OfferMenu(plugin, player, traderId, index).open()));

        List<String> styles = new ArrayList<>();
        for (Gui.Entry decoration : Gui.DECORATIONS) {
            if (ColorMenu.isOn(raw, decoration.key())) styles.add(decoration.label());
        }
        Gui.Entry colorEntry = Gui.find(Gui.COLORS, color);
        set(12, Gui.icon(colorEntry != null ? colorEntry.icon() : Material.WHITE_CONCRETE, "&e&lColor y formato del nombre",
                        "&7Color: &f" + Gui.colorLabel(color),
                        "&7Formato: &f" + (styles.isEmpty() ? "ninguno" : String.join(", ", styles)), "",
                        "&eClic para elegir"),
                c -> new ColorMenu(plugin, player, traderId, index).open());

        adjust(13, material != null ? material : Material.BARRIER, "&e&lCantidad", "amount", 1, 1, 8, 1, 64,
                amount, List.of("&7Cuántas unidades entrega cada compra."), amount);

        List<String> enchantLore = new ArrayList<>();
        enchantLore.add("&7Mejoras del item (Filo, Protección...).");
        enchantLore.add("");
        if (enchantLines.isEmpty()) enchantLore.add("&7Sin encantamientos");
        else enchantLore.addAll(enchantLines);
        enchantLore.add("");
        enchantLore.add("&eClic para editar");
        set(14, Gui.icon(Material.ENCHANTED_BOOK, "&e&lEncantamientos", enchantLore),
                c -> new EnchantMenu(plugin, player, traderId, index, 0).open());

        // Fila 2: efecto
        List<String> effectLore = new ArrayList<>();
        effectLore.add("&7Efecto de poción infinito. Cuándo se");
        effectLore.add("&7activa lo decide el tipo de activación.");
        effectLore.add("");
        effectLore.add("&7Actual: &f" + (effect == null ? "ninguno" : Gui.effectLabel(effect)));
        if (effect != null && mode == EffectMode.ARMOR && !isWearable(matName)) {
            effectLore.add("");
            effectLore.add("&c⚠ Este item no se pone como armadura:");
            effectLore.add("&cel efecto no se activará (cambia el tipo");
            effectLore.add("&cde activación para usarlo igual).");
        }
        effectLore.add("");
        effectLore.add("&eClic para elegir");
        Gui.Entry effectEntry = Gui.find(Gui.EFFECTS, effect);
        set(19, Gui.icon(effectEntry != null ? effectEntry.icon() : Material.GLASS_BOTTLE, "&d&lEfecto infinito", effectLore),
                c -> new EffectMenu(plugin, player, traderId, index).open());

        if (effect != null) {
            set(20, Gui.icon(Material.EXPERIENCE_BOTTLE, "&d&lNivel del efecto",
                            "&7Actual: &f&l" + Gui.roman(amplifier + 1), "",
                            "&eClic izquierdo: &fsubir   &eClic derecho: &fbajar"),
                    c -> {
                        int next = Math.max(0, Math.min(9, amplifier + (c.left() ? 1 : c.right() ? -1 : 0)));
                        if (next != amplifier) edit(o -> o.put("amplifier", next));
                        else refresh();
                    });
        } else {
            set(20, Gui.icon(Material.GLASS_BOTTLE, "&7Nivel del efecto", "&7Elige primero un efecto."));
        }

        if (effect != null) {
            List<String> modeLore = new ArrayList<>();
            modeLore.add("&7Cuándo está activo el efecto.");
            modeLore.add("");
            for (Gui.Entry m : Gui.MODES) {
                boolean selected = m.key().equals(mode.key);
                modeLore.add((selected ? "&a▶ &f" : "&8• &7") + m.label());
            }
            modeLore.add("");
            modeLore.addAll(modeHelp(mode));
            modeLore.add("");
            modeLore.add("&eClic izquierdo: &fsiguiente   &eClic derecho: &fanterior");
            Gui.Entry modeEntry = Gui.find(Gui.MODES, mode.key);
            set(21, Gui.icon(modeEntry != null ? modeEntry.icon() : Material.CHEST, "&d&lTipo de activación", modeLore),
                    c -> {
                        EffectMode next = mode.shift(c.right() ? -1 : 1);
                        edit(o -> {
                            // lo de siempre (armadura) no se guarda en traders.yml
                            if (next == EffectMode.ARMOR) o.remove("effect-mode");
                            else o.put("effect-mode", next.key);
                        });
                    });
        } else {
            set(21, Gui.icon(Material.GLASS_BOTTLE, "&7Tipo de activación", "&7Elige primero un efecto."));
        }

        if (effect != null && mode == EffectMode.COST) {
            adjust(22, Material.BARRIER, "&c&lSlots bloqueados", "block-slots", 1, 1, 5, 1,
                    TradeOffer.MAX_BLOCK_SLOTS, blockSlots,
                    List.of("&7Cuántos slots del inventario se llenan",
                            "&7con barreras mientras lleves el item.",
                            "&7Lo que haya en esos slots se tira al piso."), blockSlots);
        }

        // Fila 3: precio
        set(28, Gui.icon(currency, "&6&lMoneda",
                        "&7Con qué paga el jugador: &f" + currencyName + (currency == null ? " &c(no válida)" : ""), "",
                        "&eClic izquierdo: &fusar el item de mi mano",
                        "&eClic derecho: &fescribir el nombre del item"),
                c -> {
                    if (c.right()) {
                        plugin.getPrompts().ask(player,
                                "Escribe el nombre de la moneda en inglés (ejemplo: EMERALD, DIAMOND, GOLD_INGOT)",
                                text -> {
                                    Material m = parseMaterial(text.trim().toUpperCase(Locale.ROOT).replace(' ', '_'));
                                    if (m == null) {
                                        msg("&cNo existe un item llamado '" + text + "'.");
                                    } else {
                                        update(plugin, traderId, index, o -> o.put("currency", m.name()));
                                    }
                                    new OfferMenu(plugin, player, traderId, index).open();
                                },
                                () -> new OfferMenu(plugin, player, traderId, index).open());
                        return;
                    }
                    ItemStack hand = player.getInventory().getItemInMainHand();
                    if (hand.getType().isAir()) {
                        msg("&cTienes que sostener un item en la mano antes de abrir el menú.");
                        return;
                    }
                    edit(o -> o.put("currency", hand.getType().name()));
                });

        adjust(29, currency != null ? currency : Material.EMERALD, "&6&lPrecio", "price", 32, 1, 8, 1, 64,
                price, List.of("&7Cuántas monedas cuesta cada compra."), price);

        adjust(30, Material.CLOCK, "&6&lUsos máximos", "max-uses", 5, 1, 5, 1, 999,
                maxUses, List.of("&7Veces que se puede comprar", "&7antes de agotarse."), 0);

        // Fila inferior
        back(45, () -> new OffersMenu(plugin, player, traderId));

        set(47, Gui.icon(Material.SPECTRAL_ARROW, "&f&lSubir en la lista",
                        "&7Aparece antes en la tienda."), c -> move(-1));
        set(48, Gui.icon(Material.ARROW, "&f&lBajar en la lista",
                        "&7Aparece después en la tienda."), c -> move(1));

        set(49, Gui.icon(Material.SPYGLASS, "&b&lVer la tienda",
                        "&7Abre la tienda completa de este aldeano.", "",
                        "&cOjo: es una tienda real, si compras", "&cse te cobra y recibes el item."),
                c -> preview());

        set(51, Gui.icon(Material.WRITTEN_BOOK, "&f&lDuplicar oferta", "&7Crea una copia justo debajo."),
                c -> {
                    plugin.getStore().backupIfStale();
                    List<Map<String, Object>> current = plugin.getStore().offers(traderId);
                    if (index < 0 || index >= current.size()) return;
                    Map<String, Object> copy = new LinkedHashMap<>(current.get(index));
                    current.add(index + 1, copy);
                    plugin.getStore().setOffers(traderId, current);
                    index = index + 1;
                    msg("&aOferta duplicada.");
                    refresh();
                });

        set(53, Gui.icon(Material.TNT, "&c&lBorrar oferta", "&7Quita esta oferta de la tienda."),
                c -> new ConfirmMenu(plugin, player, "&c¿Borrar la oferta \"" + Gui.strip(name) + "\"?",
                        List.of("&7Se quita de la tienda del aldeano."),
                        () -> {
                            plugin.getStore().backupNow();
                            List<Map<String, Object>> current = plugin.getStore().offers(traderId);
                            if (index >= 0 && index < current.size()) {
                                current.remove(index);
                                plugin.getStore().setOffers(traderId, current);
                            }
                            new OffersMenu(plugin, player, traderId).open();
                        },
                        () -> new OfferMenu(plugin, player, traderId, index).open()).open());
    }

    private void move(int delta) {
        List<Map<String, Object>> list = plugin.getStore().offers(traderId);
        int target = index + delta;
        if (index < 0 || index >= list.size() || target < 0 || target >= list.size()) {
            refresh();
            return;
        }
        Collections.swap(list, index, target);
        plugin.getStore().setOffers(traderId, list);
        index = target;
        refresh();
    }

    private void preview() {
        TraderType type = plugin.getTraders().get(traderId.toLowerCase(Locale.ROOT));
        if (type == null) {
            msg("&cEste aldeano no tiene ofertas válidas todavía.");
            return;
        }
        Merchant merchant = Bukkit.createMerchant(Gui.text("&8" + Gui.strip(type.displayName)));
        merchant.setRecipes(plugin.getTraderManager().buildRecipes(type));
        player.openMerchant(merchant, true);
    }
}
