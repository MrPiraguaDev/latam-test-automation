package com.greensqa.automation.hooks;

import com.greensqa.common.config.Market;
import com.greensqa.common.model.Entity;
import java.util.List;

public final class SearchContext {

    private static final ThreadLocal<SearchContext> CURRENT = new ThreadLocal<>();

    private final Entity person;
    private final Market originMarket;
    private final Market destinationMarket;

    private SearchContext(Entity person, Market originMarket, Market destinationMarket) {
        this.person = person;
        this.originMarket = originMarket;
        this.destinationMarket = destinationMarket;
    }

    public static void set(Entity person, Market originMarket, Market destinationMarket) {
        CURRENT.set(new SearchContext(person, originMarket, destinationMarket));
    }

    public static SearchContext current() {
        SearchContext ctx = CURRENT.get();
        if (ctx == null) {
            throw new IllegalStateException("No hay SearchContext en este hilo: ¿corrió el hook @Before?");
        }
        return ctx;
    }

    public static void clear() {
        CURRENT.remove();
    }

    public Entity person() {
        return person;
    }

    public Market originMarket() {
        return originMarket;
    }

    public Market destinationMarket() {
        return destinationMarket;
    }

    public String originIata() {
        return originMarket.iatas().get(0);
    }

    public String destinationIata() {
        return destinationMarket.iatas().get(0);
    }

    public List<String> domesticIatas(int n) {
        return originMarket.iatas().subList(0, n);
    }
}
