package com.greensqa.automation.screenplay.questions;

import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;

public class TheSearchResults {

    private TheSearchResults() {}

    public static Question<String> url() {
        return actor -> BrowseTheWeb.as(actor).getDriver().getCurrentUrl();
    }
}
