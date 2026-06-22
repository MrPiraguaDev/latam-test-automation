package com.greensqa.common.model.strategy;

import java.util.concurrent.ThreadLocalRandom;

public class MinorPersonDocumentStrategy implements IDocumentStrategy {

    @Override
    public String generate() {
        long doc = 11_000_000L + ThreadLocalRandom.current().nextLong(89_000_000L);
        return String.valueOf(doc);
    }
}
