package com.greensqa.automation.screenplay.tasks;

import com.greensqa.automation.screenplay.interactions.ClickElement;
import com.greensqa.automation.screenplay.ui.LatamFlightSearchPage;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;

public class ClickSearchFlights implements Task {

    public static ClickSearchFlights button() {
        return new ClickSearchFlights();
    }

    @Override
    @Step("{0} hace clic en Buscar vuelos")
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(ClickElement.on(LatamFlightSearchPage.SEARCH_FLIGHTS_BUTTON), SwitchToResultsTab.now());
    }
}
