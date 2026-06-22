package com.greensqa.automation.screenplay.tasks;

import com.greensqa.automation.hooks.SearchContext;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Open;

public class OpenLatamHome implements Task {

    private static final String BASE_URL = "https://www.latamairlines.com/";

    public static OpenLatamHome page() {
        return new OpenLatamHome();
    }

    @Override
    @Step("{0} abre la página de LATAM del mercado de su país")
    public <T extends Actor> void performAs(T actor) {
        String url = BASE_URL + SearchContext.current().originMarket().urlPath();
        actor.attemptsTo(Open.url(url), DismissEntryOverlays.now());
    }
}
