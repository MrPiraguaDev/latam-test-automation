package com.greensqa.automation.screenplay.tasks;

import java.time.Duration;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class DismissEntryOverlays implements Task {

    private static final By COUNTRY_REJECT = By.cssSelector("[data-testid='country-suggestion-reject-change--button']");
    private static final By COOKIES_ACCEPT = By.cssSelector("[data-testid='cookies-politics-button--button']");

    public static DismissEntryOverlays now() {
        return new DismissEntryOverlays();
    }

    @Override
    @Step("{0} descarta los overlays de entrada (país y cookies)")
    public <T extends Actor> void performAs(T actor) {
        WebDriver driver = BrowseTheWeb.as(actor).getDriver();
        clickIfPresent(driver, COUNTRY_REJECT, 6);
        clickIfPresent(driver, COOKIES_ACCEPT, 6);
    }

    private static void clickIfPresent(WebDriver driver, By locator, int seconds) {
        try {
            WebElement element = new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.elementToBeClickable(locator));
            element.click();
        } catch (TimeoutException notPresent) {
            // El overlay no apareció en este mercado: continuar.
        }
    }
}
