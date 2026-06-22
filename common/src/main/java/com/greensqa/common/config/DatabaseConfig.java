package com.greensqa.common.config;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

public final class DatabaseConfig {

    private static final String PERSISTENCE_UNIT = "greensqa-pu";

    private static volatile EntityManagerFactory emf;

    private DatabaseConfig() {}

    public static EntityManagerFactory emf() {
        EntityManagerFactory local = emf;
        if (local == null) {
            synchronized (DatabaseConfig.class) {
                local = emf;
                if (local == null) {
                    EnvConfig env = EnvConfig.get();
                    Map<String, Object> overrides = new HashMap<>();
                    overrides.put("jakarta.persistence.jdbc.url", env.getDbUrl());
                    overrides.put("jakarta.persistence.jdbc.user", env.getDbUser());
                    overrides.put("jakarta.persistence.jdbc.password", env.getDbPassword());
                    overrides.put("jakarta.persistence.jdbc.driver", "org.postgresql.Driver");
                    local = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT, overrides);
                    emf = local;
                }
            }
        }
        return local;
    }

    public static void close() {
        synchronized (DatabaseConfig.class) {
            if (emf != null && emf.isOpen()) {
                emf.close();
            }
            emf = null;
        }
    }
}
