package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import java.util.ArrayList;

public class Departures {

    private ArrayList<Departure> departures = new ArrayList<>();

    public void addDeparture(Departure departure) {
        departures.add(departure);
    }

    public void addAllFrom(Departures other) {
        departures.addAll(other.departures);
    }

    public void clearDepartures() {
        departures.clear();
    }

    public ArrayList<Departure> getAllDepartures() {
        return departures;
    }
}
