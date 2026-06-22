package com.greensqa.automation.config;

import com.greensqa.common.config.EnvConfig;

public final class AutomationConfig {

    private static final EnvConfig ENV = EnvConfig.get();

    private AutomationConfig() {}

    public static String departureDate() {
        return ENV.getFlightDepartureDate();
    }

    public static String returnDate() {
        return ENV.getFlightReturnDate();
    }

    public static boolean shouldRunGenerator() {
        return ENV.isRunDataGenerator();
    }
}
