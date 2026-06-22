package com.greensqa.common.model.strategy;

import java.util.concurrent.ThreadLocalRandom;

public class CompanyDocumentStrategy implements IDocumentStrategy {

    @Override
    public String generate() {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        int total = 9 + rnd.nextInt(2);
        StringBuilder sb = new StringBuilder(total).append('9');
        for (int i = 1; i < total; i++) {
            sb.append(rnd.nextInt(10));
        }
        return sb.toString();
    }
}
