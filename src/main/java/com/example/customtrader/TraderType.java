package com.example.customtrader;

import java.util.List;

/**
 * Un tipo de aldeano definido en config.yml (seccion "traders").
 * Cada tipo tiene su propio nombre, mensaje de anuncio y lista de ofertas.
 */
public class TraderType {

    public final String id;
    public final String displayName;
    public final int weight;
    public final String professionName;
    public final String announceMessage;
    public final String despawnMessage;
    public final List<TradeOffer> offers;

    public TraderType(String id, String displayName, int weight, String professionName,
                      String announceMessage, String despawnMessage, List<TradeOffer> offers) {
        this.id = id;
        this.displayName = displayName;
        this.weight = weight;
        this.professionName = professionName;
        this.announceMessage = announceMessage;
        this.despawnMessage = despawnMessage;
        this.offers = offers;
    }
}
