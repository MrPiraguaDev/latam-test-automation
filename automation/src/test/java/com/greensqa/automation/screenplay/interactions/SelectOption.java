package com.greensqa.automation.screenplay.interactions;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.targets.Target;

/**
 * Selección en un dropdown custom (no &lt;select&gt; nativo, que es lo común
 * en LATAM y otros sites React). Hace clic sobre el control y luego sobre
 * la opción cuyo locator se pasa por separado. Para &lt;select&gt; nativo,
 * Serenity ya ofrece {@link net.serenitybdd.screenplay.actions.SelectFromOptions}.
 */
public class SelectOption implements Interaction {

    private final Target control;
    private final Target option;

    SelectOption(Target control, Target option) {
        this.control = control;
        this.option = option;
    }

    public static Builder from(Target control) {
        return new Builder(control);
    }

    public static class Builder {
        private final Target control;

        private Builder(Target control) {
            this.control = control;
        }

        public SelectOption choose(Target option) {
            return Tasks.instrumented(SelectOption.class, control, option);
        }
    }

    @Override
    @Step("{0} selecciona #option en #control")
    public <T extends Actor> void performAs(T actor) {
        // Vía ClickElement (no Click directo): así espera visibilidad, scrollea y,
        // si un backdrop/overlay intercepta el clic, recae en un clic JS.
        actor.attemptsTo(ClickElement.on(control), ClickElement.on(option));
    }
}
