package com.greensqa.common.model.strategy;

import java.util.concurrent.ThreadLocalRandom;

public class AdultPersonDocumentStrategy implements IDocumentStrategy {

    @Override
    public String generate() {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        int digits = 9 + rnd.nextInt(3);
        long min = (long) Math.pow(10, digits - 1);
        long max = (long) Math.pow(10, digits);
        return String.valueOf(rnd.nextLong(min, max));
    }
}
