package com.greensqa.automation.stepdefinitions;

import com.greensqa.automation.config.AutomationConfig;
import com.greensqa.automation.hooks.SearchContext;
import com.greensqa.automation.screenplay.actors.UserActor;
import com.greensqa.automation.screenplay.questions.TheSearchResults;
import com.greensqa.automation.screenplay.tasks.ClickSearchFlights;
import com.greensqa.automation.screenplay.tasks.EnterDates;
import com.greensqa.automation.screenplay.tasks.EnterDestination;
import com.greensqa.automation.screenplay.tasks.EnterOrigin;
import com.greensqa.automation.screenplay.tasks.OpenLatamHome;
import com.greensqa.automation.screenplay.tasks.SearchMultiDestination;
import com.greensqa.automation.screenplay.tasks.SelectCabin;
import com.greensqa.automation.screenplay.tasks.SelectTripType;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import java.util.List;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.ensure.Ensure;

public class FlightSearchSteps {

    private Actor actor() {
        return UserActor.inSpotlight();
    }

    @Dado("el usuario está en la página de LATAM de su país")
    public void elUsuarioEstaEnLaPaginaDeLatam() {
        UserActor.enterStage().attemptsTo(OpenLatamHome.page());
    }

    @Cuando("selecciona tipo de viaje {string}")
    public void seleccionaTipoDeViaje(String tipo) {
        actor().attemptsTo(SelectTripType.from(tipo));
    }

    @Y("busca un vuelo internacional desde su país a otro destino")
    public void buscaVueloInternacional() {
        SearchContext ctx = SearchContext.current();
        actor().attemptsTo(EnterOrigin.code(ctx.originIata()), EnterDestination.code(ctx.destinationIata()));
    }

    @Y("busca una ruta multidestino nacional en su país")
    public void buscaRutaMultidestinoNacional() {
        List<String> iatas = SearchContext.current().domesticIatas(3);
        actor().attemptsTo(SearchMultiDestination.withSegments(List.of(
                new SearchMultiDestination.Segment(iatas.get(0), iatas.get(1), AutomationConfig.departureDate()),
                new SearchMultiDestination.Segment(iatas.get(1), iatas.get(2), AutomationConfig.returnDate()))));
    }

    @Y("selecciona cabina {string}")
    public void seleccionaCabina(String cabin) {
        actor().attemptsTo(SelectCabin.named(cabin));
    }

    @Y("ingresa las fechas de viaje configuradas en el entorno")
    public void ingresaFechasConfiguradas() {
        actor().attemptsTo(EnterDates.departing(AutomationConfig.departureDate(), AutomationConfig.returnDate()));
    }

    @Y("ingresa la fecha de ida configurada en el entorno")
    public void ingresaFechaIdaConfigurada() {
        actor().attemptsTo(EnterDates.oneWay(AutomationConfig.departureDate()));
    }

    @Y("realiza la búsqueda")
    public void realizaLaBusqueda() {
        actor().attemptsTo(ClickSearchFlights.button());
    }

    @Entonces("se muestran los resultados de búsqueda para la ruta seleccionada")
    public void resultadosParaLaRutaSeleccionada() {
        SearchContext ctx = SearchContext.current();
        String url = TheSearchResults.url().answeredBy(actor()).toLowerCase();
        actor().attemptsTo(
                        Ensure.that(url).contains(ctx.originIata().toLowerCase()),
                        Ensure.that(url).contains(ctx.destinationIata().toLowerCase()));
    }

    @Entonces("se muestra la página de resultados de búsqueda multidestino")
    public void resultadosMultidestino() {
        String url = TheSearchResults.url().answeredBy(actor()).toLowerCase();
        actor().attemptsTo(Ensure.that(url).contains("multi"));
    }
}
