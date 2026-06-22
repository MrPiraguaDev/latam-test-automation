package com.greensqa.automation.screenplay.tasks;

import com.greensqa.automation.screenplay.interactions.ClickElement;
import com.greensqa.automation.screenplay.ui.LatamFlightSearchPage;
import java.util.Arrays;
import java.util.stream.Collectors;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.targets.Target;

public class SelectTripType implements Task {

    public enum Type {
        ROUND_TRIP("ida y vuelta"),
        ONE_WAY("solo ida"),
        MULTI_CITY("multidestino");

        private final String label;

        Type(String label) {
            this.label = label;
        }

        static Type fromLabel(String text) {
            String normalized = text == null ? "" : text.trim().toLowerCase().replaceAll("\\s+", " ");
            return Arrays.stream(values())
                    .filter(t -> t.label.equals(normalized))
                    .findFirst()
                    .orElseThrow(() ->
                            new IllegalArgumentException("Tipo de viaje no válido: '" + text + "'. Valores permitidos: "
                                    + Arrays.stream(values()).map(t -> t.label).collect(Collectors.joining(", "))));
        }
    }

    private final Type type;

    private SelectTripType(Type type) {
        this.type = type;
    }

    public static SelectTripType from(String label) {
        return new SelectTripType(Type.fromLabel(label));
    }

    @Override
    @Step("{0} selecciona tipo de viaje #type")
    public <T extends Actor> void performAs(T actor) {
        Target option;
        switch (type) {
            case ROUND_TRIP -> option = LatamFlightSearchPage.ROUND_TRIP_OPTION;
            case ONE_WAY -> option = LatamFlightSearchPage.ONE_WAY_OPTION;
            case MULTI_CITY -> option = LatamFlightSearchPage.MULTI_CITY_OPTION;
            default -> throw new IllegalStateException("Tipo de viaje sin mapear: " + type);
        }
        actor.attemptsTo(ClickElement.on(option));
    }
}
