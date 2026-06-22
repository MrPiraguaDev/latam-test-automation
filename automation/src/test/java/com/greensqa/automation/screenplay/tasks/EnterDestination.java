package com.greensqa.automation.screenplay.tasks;

import com.greensqa.automation.screenplay.interactions.ClickElement;
import com.greensqa.automation.screenplay.interactions.EnterText;
import com.greensqa.automation.screenplay.ui.LatamFlightSearchPage;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;

public class EnterDestination implements Task {

    private final String iata;

    private EnterDestination(String iata) {
        this.iata = iata;
    }

    public static EnterDestination code(String iata) {
        return new EnterDestination(iata);
    }

    @Override
    @Step("{0} ingresa destino #iata")
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(
                ClickElement.on(LatamFlightSearchPage.DESTINATION_INPUT),
                EnterText.theValue(iata).into(LatamFlightSearchPage.DESTINATION_INPUT),
                ClickElement.on(LatamFlightSearchPage.FIRST_AIRPORT_OPTION));
    }
}
