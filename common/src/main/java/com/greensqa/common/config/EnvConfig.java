package com.greensqa.common.config;

import io.github.cdimascio.dotenv.Dotenv;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class EnvConfig {

    private static final EnvConfig INSTANCE = new EnvConfig();

    private final Dotenv dotenv;

    private EnvConfig() {
        this.dotenv = Dotenv.configure()
                .directory(locateEnvDirectory())
                .ignoreIfMissing()
                .ignoreIfMalformed()
                .load();
    }

    private static String locateEnvDirectory() {
        Path cursor = Paths.get("").toAbsolutePath();
        while (cursor != null) {
            if (Files.exists(cursor.resolve(".env"))) {
                return cursor.toString();
            }
            cursor = cursor.getParent();
        }
        return Paths.get("").toAbsolutePath().toString();
    }

    public static EnvConfig get() {
        return INSTANCE;
    }

    public String getDbUrl() {
        return require("DB_URL");
    }

    public String getDbUser() {
        return require("DB_USER");
    }

    public String getDbPassword() {
        return require("DB_PASSWORD");
    }

    public int getNPersons() {
        return Integer.parseInt(optional("N_PERSONS", "0"));
    }

    public int getNCompanies() {
        return Integer.parseInt(optional("N_COMPANIES", "0"));
    }

    public boolean isParallelEnabled() {
        return Boolean.parseBoolean(optional("PARALLEL_ENABLED", "false"));
    }

    public int getParallelThreads() {
        return Integer.parseInt(optional("PARALLEL_THREADS", "4"));
    }

    public boolean isEmailEnabled() {
        return Boolean.parseBoolean(optional("EMAIL_ENABLED", "false"));
    }

    public String getEmailHost() {
        return optional("EMAIL_HOST", "");
    }

    public int getEmailPort() {
        return Integer.parseInt(optional("EMAIL_PORT", "587"));
    }

    public String getEmailUser() {
        return optional("EMAIL_USER", "");
    }

    public String getEmailPassword() {
        return optional("EMAIL_PASSWORD", "");
    }

    public String getEmailRecipient() {
        return optional("EMAIL_RECIPIENT", "");
    }

    public boolean isRunDataGenerator() {
        return Boolean.parseBoolean(optional("RUN_DATA_GENERATOR", "false"));
    }

    public String getFlightDepartureDate() {
        return optional("FLIGHT_DEPARTURE_DATE", "");
    }

    public String getFlightReturnDate() {
        return optional("FLIGHT_RETURN_DATE", "");
    }

    public String getFlightOrigin() {
        return optional("FLIGHT_ORIGIN", "BOG");
    }

    public String getFlightDestination() {
        return optional("FLIGHT_DESTINATION", "SCL");
    }

    public Market getMarket() {
        return Market.fromCode(optional("MARKET", "CO"));
    }

    private String optional(String key, String def) {
        String v = System.getenv(key);
        if (v == null || v.isBlank()) {
            v = dotenv.get(key);
        }
        return (v == null || v.isBlank()) ? def : v;
    }

    private String require(String key) {
        String v = optional(key, null);
        if (v == null) {
            throw new IllegalStateException("Variable de entorno requerida no encontrada: " + key);
        }
        return v;
    }
}
