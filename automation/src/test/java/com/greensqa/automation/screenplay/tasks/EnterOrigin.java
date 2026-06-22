package com.greensqa.automation.screenplay.tasks;

import com.greensqa.automation.screenplay.interactions.ClickElement;
import com.greensqa.automation.screenplay.interactions.EnterText;
import com.greensqa.automation.screenplay.ui.LatamFlightSearchPage;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;

public class EnterOrigin implements Task {

    private final String iata;

    private EnterOrigin(String iata) {
        this.iata = iata;
    }

    public static EnterOrigin code(String iata) {
        return new EnterOrigin(iata);
    }

    @Override
    @Step("{0} ingresa origen #iata")
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(
                ClickElement.on(LatamFlightSearchPage.ORIGIN_INPUT),
                EnterText.theValue(iata).into(LatamFlightSearchPage.ORIGIN_INPUT),
                ClickElement.on(LatamFlightSearchPage.FIRST_AIRPORT_OPTION));
    }
}
