package com.greensqa.generator.generator;

import com.greensqa.common.config.Market;
import com.greensqa.common.model.Entity;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Asigna residencia coherente desde un mercado LATAM (fuente única {@link Market}):
 * país, una ciudad de ese país e idioma oficial del mercado. Así toda persona
 * generada mapea a una URL localizada e IATAs reales que la automatización usará.
 */
final class Residences {

    private Residences() {}

    static void apply(Entity e) {
        Market[] markets = Market.values();
        Market market = markets[ThreadLocalRandom.current().nextInt(markets.length)];
        List<String> cities = market.cities();
        e.setPaisResidencia(market.displayName());
        e.setCiudadResidencia(cities.get(ThreadLocalRandom.current().nextInt(cities.size())));
        e.setIdioma(market.language());
    }
}
