package com.greensqa.automation.screenplay.interactions;

import static org.hamcrest.Matchers.is;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.actions.Clear;
import net.serenitybdd.screenplay.actions.Enter;
import net.serenitybdd.screenplay.targets.Target;
import net.serenitybdd.screenplay.waits.WaitUntil;

/**
 * Entrada de texto con valor agregado:
 *  - espera a que el input sea visible
 *  - limpia el contenido previo antes de escribir (evita texto residual de
 *    pruebas anteriores cuando el sitio precarga sugerencias)
 */
public class EnterText implements Interaction {

    private final String value;
    private final Target target;

    EnterText(String value, Target target) {
        this.value = value;
        this.target = target;
    }

    public static Builder theValue(String value) {
        return new Builder(value);
    }

    public static class Builder {
        private final String value;

        private Builder(String value) {
            this.value = value;
        }

        public EnterText into(Target target) {
            return Tasks.instrumented(EnterText.class, value, target);
        }
    }

    @Override
    @Step("{0} ingresa #value en #target")
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(
                WaitUntil.the(target, is(net.serenitybdd.screenplay.matchers.WebElementStateMatchers.isVisible()))
                        .forNoMoreThan(10)
                        .seconds(),
                Clear.field(target),
                Enter.theValue(value).into(target));
    }
}
