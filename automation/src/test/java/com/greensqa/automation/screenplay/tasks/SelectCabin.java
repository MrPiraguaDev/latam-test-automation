package com.greensqa.automation.screenplay.tasks;

import com.greensqa.automation.screenplay.interactions.SelectOption;
import com.greensqa.automation.screenplay.ui.LatamFlightSearchPage;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.targets.Target;

public class SelectCabin implements Task {

    private final String cabin;

    private SelectCabin(String cabin) {
        this.cabin = cabin;
    }

    public static SelectCabin named(String cabin) {
        return new SelectCabin(cabin);
    }

    @Override
    @Step("{0} selecciona cabina #cabin")
    public <T extends Actor> void performAs(T actor) {
        Target option =
                Target.the("opción de cabina " + cabin).locatedBy(LatamFlightSearchPage.cabinOptionLocator(cabin));
        actor.attemptsTo(SelectOption.from(LatamFlightSearchPage.CABIN_DROPDOWN).choose(option));
    }
}
