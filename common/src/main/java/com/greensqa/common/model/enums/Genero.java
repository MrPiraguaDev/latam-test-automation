package com.greensqa.common.model.enums;

public enum Genero {
    MASCULINO("Masculino"),
    FEMENINO("Femenino"),
    NO_APLICA("No aplica");

    private final String label;

    Genero(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
