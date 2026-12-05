package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import java.util.ArrayList;

public class DeparturesSummary {

    private ArrayList<Departure> departures = new ArrayList<>();

    public void addDeparture(Departure departure) {
        departures.add(departure);
    }

    public ArrayList<Departure> getAllDepartures() {
        return departures;
    }
}
