package com.greensqa.automation.screenplay.interactions;

import static org.hamcrest.Matchers.is;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import net.serenitybdd.screenplay.actions.Scroll;
import net.serenitybdd.screenplay.targets.Target;
import net.serenitybdd.screenplay.waits.WaitUntil;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

/**
 * Click con valor agregado:
 *  - scrollea el elemento a la vista
 *  - espera explícita a que esté visible antes de clickear
 *  - si un overlay intercepta el clic nativo (caso real en LATAM: un icono
 *    flotante tapa el chip "solo ida"), reintenta con un clic vía JavaScript
 *    que dispara el evento directamente sobre el elemento, sin depender de
 *    coordenadas libres de obstrucción.
 */
public class ClickElement implements Interaction {

    private final Target target;

    ClickElement(Target target) {
        this.target = target;
    }

    public static ClickElement on(Target target) {
        return Tasks.instrumented(ClickElement.class, target);
    }

    @Override
    @Step("{0} hace clic en #target")
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(
                WaitUntil.the(target, is(net.serenitybdd.screenplay.matchers.WebElementStateMatchers.isVisible()))
                        .forNoMoreThan(10)
                        .seconds(),
                Scroll.to(target));
        // Clic directo (no la acción instrumentada Click.on): así una intercepción
        // no queda registrada como sub-step fallido en el reporte antes de poder
        // recuperarnos. Si un overlay tapa el punto de clic, reintentamos vía JS.
        WebElement element = target.resolveFor(actor);
        try {
            element.click();
        } catch (ElementClickInterceptedException intercepted) {
            JavascriptExecutor js = (JavascriptExecutor) BrowseTheWeb.as(actor).getDriver();
            js.executeScript("arguments[0].click();", element);
        }
    }
}
