package com.greensqa.generator.generator;

import com.greensqa.common.model.Entity;
import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ThreadLocalRandom;

final class BirthDates {

    static final int MIN_AGE = 11;
    static final int MAX_AGE = 79;

    private BirthDates() {}

    static void apply(Entity e) {
        LocalDate fechaNacimiento = random(MIN_AGE, MAX_AGE);
        e.setFechaNacimiento(fechaNacimiento);
        e.setEdad(Period.between(fechaNacimiento, LocalDate.now()).getYears());
    }

    private static LocalDate random(int minAge, int maxAge) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        int targetAge = minAge + rnd.nextInt(maxAge - minAge + 1);
        LocalDate today = LocalDate.now();
        LocalDate latest = today.minusYears(targetAge); // cumple targetAge justo hoy
        LocalDate earliest = today.minusYears(targetAge + 1L).plusDays(1);
        long span = ChronoUnit.DAYS.between(earliest, latest);
        return earliest.plusDays(rnd.nextLong(span + 1));
    }
}
