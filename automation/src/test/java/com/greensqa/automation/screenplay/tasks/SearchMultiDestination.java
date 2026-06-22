package com.greensqa.automation.screenplay.tasks;

import com.greensqa.automation.screenplay.interactions.ClickElement;
import com.greensqa.automation.screenplay.interactions.EnterText;
import com.greensqa.automation.screenplay.ui.LatamFlightSearchPage;
import java.util.List;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;

public class SearchMultiDestination implements Task {

    public record Segment(String origin, String destination, String date) {}

    private final List<Segment> segments;

    private SearchMultiDestination(List<Segment> segments) {
        this.segments = segments;
    }

    public static SearchMultiDestination withSegments(List<Segment> segments) {
        return new SearchMultiDestination(segments);
    }

    @Override
    @Step("{0} completa los tramos de la búsqueda multidestino")
    public <T extends Actor> void performAs(T actor) {
        int n = 1;
        for (Segment seg : segments) {
            actor.attemptsTo(
                    ClickElement.on(LatamFlightSearchPage.originSegment(n)),
                    EnterText.theValue(seg.origin()).into(LatamFlightSearchPage.originSegment(n)),
                    ClickElement.on(LatamFlightSearchPage.FIRST_AIRPORT_OPTION),
                    ClickElement.on(LatamFlightSearchPage.destinationSegment(n)),
                    EnterText.theValue(seg.destination()).into(LatamFlightSearchPage.destinationSegment(n)),
                    ClickElement.on(LatamFlightSearchPage.FIRST_AIRPORT_OPTION),
                    ClickElement.on(LatamFlightSearchPage.departureSegment(n)));
            EnterDates.selectSegmentDay(actor, n, seg.date());
            n++;
        }
    }
}
