package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import java.util.ArrayList;

public class Departures extends ArrayList<Departure> {

    public void addDeparture(Departure departure) {
        add(departure);
    }

}
