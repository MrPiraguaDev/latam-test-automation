package com.greensqa.common.config;

import java.util.List;
import java.util.Optional;

public enum Market {
    CO(
            "Colombia",
            "co",
            "es",
            "COLOMBIA",
            "Español",
            true,
            List.of(
                    new Airport("Bogotá", "BOG"),
                    new Airport("Medellín", "MDE"),
                    new Airport("Cali", "CLO"),
                    new Airport("Barranquilla", "BAQ"),
                    new Airport("Cartagena", "CTG"))),
    CL(
            "Chile",
            "cl",
            "es",
            "CHILE",
            "Español",
            false,
            List.of(
                    new Airport("Santiago", "SCL"),
                    new Airport("Antofagasta", "ANF"),
                    new Airport("Concepción", "CCP"),
                    new Airport("Calama", "CJC"),
                    new Airport("Puerto Montt", "PMC"))),
    PE(
            "Perú",
            "pe",
            "es",
            "PERÚ",
            "Español",
            false,
            List.of(
                    new Airport("Lima", "LIM"),
                    new Airport("Cusco", "CUZ"),
                    new Airport("Arequipa", "AQP"),
                    new Airport("Piura", "PIU"),
                    new Airport("Iquitos", "IQT"))),
    EC(
            "Ecuador",
            "ec",
            "es",
            "ECUADOR",
            "Español",
            true,
            List.of(
                    new Airport("Quito", "UIO"),
                    new Airport("Guayaquil", "GYE"),
                    new Airport("Cuenca", "CUE"),
                    new Airport("Manta", "MEC"),
                    new Airport("Galápagos", "GPS"))),
    BR(
            "Brasil",
            "br",
            "pt",
            "BRASIL",
            "Portugués",
            false,
            List.of(
                    new Airport("São Paulo", "GRU"),
                    new Airport("Río de Janeiro", "GIG"),
                    new Airport("Brasilia", "BSB"),
                    new Airport("Salvador", "SSA"),
                    new Airport("Porto Alegre", "POA"))),
    US(
            "Estados Unidos",
            "us",
            "en",
            "ESTADOS UNIDOS",
            "Inglés",
            false,
            List.of(
                    new Airport("Miami", "MIA"),
                    new Airport("Nueva York", "JFK"),
                    new Airport("Los Ángeles", "LAX"),
                    new Airport("Orlando", "MCO"),
                    new Airport("Fort Lauderdale", "FLL"))),
    AR(
            "Argentina",
            "ar",
            "es",
            "ARGENTINA",
            "Español",
            false,
            List.of(
                    new Airport("Buenos Aires", "EZE"),
                    new Airport("Córdoba", "COR"),
                    new Airport("Mendoza", "MDZ"),
                    new Airport("Bariloche", "BRC"),
                    new Airport("Rosario", "ROS")));

    public record Airport(String city, String iata) {}

    private final String displayName;
    private final String countryCode;
    private final String languageCode;
    private final String nationality;
    private final String language;
    private final boolean supportsMultiCity;
    private final List<Airport> airports;

    Market(
            String displayName,
            String countryCode,
            String languageCode,
            String nationality,
            String language,
            boolean supportsMultiCity,
            List<Airport> airports) {
        this.displayName = displayName;
        this.countryCode = countryCode;
        this.languageCode = languageCode;
        this.nationality = nationality;
        this.language = language;
        this.supportsMultiCity = supportsMultiCity;
        this.airports = airports;
    }

    public String displayName() {
        return displayName;
    }

    public String urlPath() {
        return countryCode + "/" + languageCode;
    }

    public String nationality() {
        return nationality;
    }

    public String language() {
        return language;
    }

    public boolean supportsMultiCity() {
        return supportsMultiCity;
    }

    public List<Airport> airports() {
        return airports;
    }

    public List<String> iatas() {
        return airports.stream().map(Airport::iata).toList();
    }

    public List<String> cities() {
        return airports.stream().map(Airport::city).toList();
    }

    public static Market fromCode(String code) {
        if (code == null || code.isBlank()) {
            return CO;
        }
        return Market.valueOf(code.trim().toUpperCase());
    }

    public static Optional<Market> fromCountryName(String countryName) {
        if (countryName == null || countryName.isBlank()) {
            return Optional.empty();
        }
        String target = countryName.trim();
        for (Market m : values()) {
            if (m.displayName.equalsIgnoreCase(target)) {
                return Optional.of(m);
            }
        }
        return Optional.empty();
    }

    public static List<String> countryNames() {
        return java.util.Arrays.stream(values()).map(Market::displayName).toList();
    }

    public static List<String> multiCityCountryNames() {
        return java.util.Arrays.stream(values())
                .filter(Market::supportsMultiCity)
                .map(Market::displayName)
                .toList();
    }

    /**
     * Un mercado DISTINTO al de origen, para una ruta internacional.
     */
    public static Market internationalDestinationFor(Market origin) {
        for (Market m : values()) {
            if (m != origin) {
                return m;
            }
        }
        throw new IllegalStateException("Se necesita más de un mercado para una ruta internacional");
    }
}
