package com.greensqa.automation.screenplay.ui;

import com.greensqa.common.model.enums.Cabin;
import net.serenitybdd.screenplay.targets.Target;

public class LatamFlightSearchPage {

    public static final Target ORIGIN_INPUT =
            Target.the("Input del campo Desde").locatedBy("[data-testid='fsb-origin--text-field']");

    public static final Target DESTINATION_INPUT =
            Target.the("Input del campo Hacia").locatedBy("[data-testid='fsb-destination--text-field']");

    public static final Target ROUND_TRIP_OPTION =
            Target.the("opción ida y vuelta").locatedBy("[data-testid='fsb-round-trip']");

    public static final Target ONE_WAY_OPTION = Target.the("opción solo ida").locatedBy("[data-testid='fsb-one-way']");

    public static final Target MULTI_CITY_OPTION =
            Target.the("opción multidestino").locatedBy("[data-testid='fsb-multicity']");

    public static final Target FIRST_AIRPORT_OPTION =
            Target.the("primera opción de aeropuerto").locatedBy("[data-testid$='_airport--autocomplete__listitem']");

    public static Target originSegment(int n) {
        return Target.the("origen tramo " + n)
                .locatedBy(String.format("[data-testid='fsb-origin-segment-%d--text-field']", n));
    }

    public static Target destinationSegment(int n) {
        return Target.the("destino tramo " + n)
                .locatedBy(String.format("[data-testid='fsb-destination-segment-%d--text-field']", n));
    }

    public static Target departureSegment(int n) {
        return Target.the("fecha tramo " + n).locatedBy(String.format("[data-testid='fsb-departure-segment-%d']", n));
    }

    public static Target segmentDayCell(int n, String isoDate) {
        return Target.the("día " + isoDate + " tramo " + n)
                .locatedBy(String.format(
                        "[data-testid='fsb-departure-segment-calendar-%d--calendar'] [data-testid='date-%s']",
                        n, isoDate));
    }

    public static Target segmentCalendarNextMonth(int n) {
        return Target.the("mes siguiente tramo " + n)
                .locatedBy(String.format("[data-testid='fsb-departure-segment-calendar-%d--btn-next-month']", n));
    }

    public static final Target CABIN_DROPDOWN =
            Target.the("dropdown de cabina").locatedBy("[data-testid='fsb-cabin--select__trigger--text-field']");

    public static String cabinOptionLocator(String cabin) {
        String key = Cabin.fromLabel(cabin).getLabel().toLowerCase().replaceAll("\\s", "");
        return String.format("[data-testid='%s--autocomplete__listitem']", key);
    }

    public static final Target DEPARTURE_DATE_INPUT =
            Target.the("input fecha de ida").locatedBy("[data-testid='fsb-departure--text-field']");

    public static final Target RETURN_DATE_INPUT =
            Target.the("input fecha de vuelta").locatedBy("[data-testid='fsb-return--text-field']");

    public static final Target CALENDAR_NEXT_MONTH =
            Target.the("avanzar mes en calendario").locatedBy("[data-testid='fsb-calendar-desktop--btn-next-month']");

    public static String dayCellLocator(String isoDate) {
        return String.format("[data-testid='date-%s']", isoDate);
    }

    public static final Target SEARCH_FLIGHTS_BUTTON =
            Target.the("botón Buscar vuelos").locatedBy("[data-testid='fsb-search-flights--button']");
}
