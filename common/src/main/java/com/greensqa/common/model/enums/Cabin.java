package com.greensqa.common.model.enums;

import java.util.Arrays;
import java.util.stream.Collectors;

public enum Cabin {
    ECONOMY("Economy"),
    PREMIUM_ECONOMY("Premium Economy"),
    PREMIUM_BUSINESS("Premium Business");

    private final String label;

    Cabin(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Cabin fromLabel(String text) {
        String normalized = text == null ? "" : text.trim().toLowerCase().replaceAll("\\s+", " ");
        return Arrays.stream(values())
                .filter(c -> c.label.toLowerCase().equals(normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cabina no válida: '" + text + "'. Valores permitidos: "
                        + Arrays.stream(values()).map(Cabin::getLabel).collect(Collectors.joining(", "))));
    }
}
