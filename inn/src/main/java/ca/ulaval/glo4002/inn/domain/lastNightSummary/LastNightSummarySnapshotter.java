package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.interfaces.rest.LastNightSummary;

public class LastNightSummarySnapshotter {

    private final Pantry pantry;
    private final Departures departures;
    private final int currentNight;

    public LastNightSummarySnapshotter(Pantry pantry, Departures departures, int currentNight) {
        this.pantry = pantry;
        this.departures = departures;
        this.currentNight = currentNight;
    }

    public LastNightSummary snapshotLastNightSummary() {
        Servings servingsSnapshot = new Servings();
        pantry.addServingSnapshot(servingsSnapshot);
        Departures departuresSnapshot = new Departures();
        departuresSnapshot.addAll(departures);
        return new LastNightSummary(currentNight, servingsSnapshot, departuresSnapshot);
    }
}
