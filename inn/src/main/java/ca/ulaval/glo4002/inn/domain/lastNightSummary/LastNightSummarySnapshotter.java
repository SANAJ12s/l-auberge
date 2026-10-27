package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.interfaces.rest.LastNightSummary;

public class LastNightSummarySnapshotter {

    private final Pantry pantry;
    private final Departures departures;

    public LastNightSummarySnapshotter(Pantry pantry, Departures departures) {
        this.pantry = pantry;
        this.departures = departures;
    }

    public LastNightSummary snapshotLastNightSummary(int currentNight, Shift shift) {
        Servings servingsSnapshot = new Servings();
        pantry.addServingSnapshot(servingsSnapshot);
        Departures departuresSnapshot = new Departures();
        departuresSnapshot.addAll(departures);
        Shift shiftSnapshot = new Shift(
                shift.staffingPolicy(),
                shift.freshnessPolicy(),
                shift.houseKeeping(),
                pantry.summarizeReserves(),
                shift.resting(),
                shift.exhausted());
        return new LastNightSummary(currentNight, servingsSnapshot, departuresSnapshot, shiftSnapshot);
    }
}
