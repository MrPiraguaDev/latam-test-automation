package com.greensqa.automation.screenplay.tasks;

import static org.hamcrest.Matchers.is;

import com.greensqa.automation.screenplay.interactions.ClickElement;
import com.greensqa.automation.screenplay.ui.LatamFlightSearchPage;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.matchers.WebElementStateMatchers;
import net.serenitybdd.screenplay.questions.Visibility;
import net.serenitybdd.screenplay.targets.Target;
import net.serenitybdd.screenplay.waits.WaitUntil;

public class EnterDates implements Task {

    private static final int MAX_MONTH_HOPS = 14;

    private final String departure;
    private final String returnDate;

    private EnterDates(String d, String r) {
        this.departure = d;
        this.returnDate = r;
    }

    /** Ida y vuelta: fecha de salida y de retorno. */
    public static EnterDates departing(String d, String r) {
        return new EnterDates(d, r);
    }

    /** Solo ida: únicamente la fecha de salida. */
    public static EnterDates oneWay(String d) {
        return new EnterDates(d, null);
    }

    @Override
    @Step("{0} selecciona las fechas de viaje en el calendario")
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(ClickElement.on(LatamFlightSearchPage.DEPARTURE_DATE_INPUT)); // abre el calendario
        selectDay(actor, departure);
        if (returnDate != null && !returnDate.isBlank()) {
            selectDay(actor, returnDate); // mismo modal, sin tocar otro selector
        }
    }

    public static <T extends Actor> void selectDay(T actor, String ddMMyyyy) {
        String isoDate = toIso(ddMMyyyy);
        Target cell = Target.the("día " + isoDate).locatedBy(LatamFlightSearchPage.dayCellLocator(isoDate));
        selectDay(actor, cell, LatamFlightSearchPage.CALENDAR_NEXT_MONTH);
    }

    public static <T extends Actor> void selectSegmentDay(T actor, int segment, String ddMMyyyy) {
        String isoDate = toIso(ddMMyyyy);
        selectDay(
                actor,
                LatamFlightSearchPage.segmentDayCell(segment, isoDate),
                LatamFlightSearchPage.segmentCalendarNextMonth(segment));
    }

    private static <T extends Actor> void selectDay(T actor, Target dayCell, Target nextMonth) {
        for (int i = 0; i < MAX_MONTH_HOPS && !Visibility.of(dayCell).answeredBy(actor); i++) {
            actor.attemptsTo(ClickElement.on(nextMonth));
        }
        actor.attemptsTo(WaitUntil.the(dayCell, is(WebElementStateMatchers.isClickable()))
                .forNoMoreThan(15)
                .seconds());
        actor.attemptsTo(ClickElement.on(dayCell));
    }

    private static String toIso(String ddMMyyyy) {
        String[] p = ddMMyyyy.split("/");
        if (p.length != 3) {
            throw new IllegalArgumentException("Fecha esperada dd/MM/yyyy, fue: " + ddMMyyyy);
        }
        return p[2] + "-" + p[1] + "-" + p[0];
    }
}
