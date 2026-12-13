package com.example.customtrader;

/**
 * Cuando esta activo el efecto infinito de un item. Se guarda como texto
 * ("armor", "passive", "held" o "cost") en traders.yml y dentro del item.
 */
public enum EffectMode {

    /** Lo de siempre: solo con la pieza puesta (los 4 slots de armadura). */
    ARMOR("armor"),
    /** Con tener el item en cualquier parte: inventario, barra rapida o mano secundaria. */
    PASSIVE("passive"),
    /** Solo si esta en la barra rapida (las 9 casillas) o en la mano secundaria. */
    HELD("held"),
    /** Igual que PASSIVE, pero ademas bloquea slots del inventario con barreras. */
    COST("cost");

    /** Donde esta un item dentro del inventario del jugador. */
    public enum Place {
        ARMOR, HOTBAR, BAG, OFFHAND
    }

    public final String key;

    EffectMode(String key) {
        this.key = key;
    }

    /** Dice si el efecto esta activo cuando el item esta en ese lugar. */
    public boolean activeIn(Place place) {
        return switch (this) {
            case ARMOR -> place == Place.ARMOR;
            case PASSIVE, COST -> true;
            case HELD -> place == Place.HOTBAR || place == Place.OFFHAND;
        };
    }

    /** El modo siguiente de la lista (delta = 1) o el anterior (delta = -1). */
    public EffectMode shift(int delta) {
        EffectMode[] all = values();
        return all[Math.floorMod(ordinal() + delta, all.length)];
    }

    /** Lee el texto guardado. Si falta o no se entiende, es el modo de siempre (armadura). */
    public static EffectMode fromKey(String key) {
        if (key != null) {
            for (EffectMode mode : values()) {
                if (mode.key.equalsIgnoreCase(key.trim())) return mode;
            }
        }
        return ARMOR;
    }
}
