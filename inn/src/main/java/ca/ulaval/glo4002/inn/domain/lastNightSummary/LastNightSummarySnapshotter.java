package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;

public class LastNightSummarySnapshotter {

    private final Pantry pantry;
    private final Departures departures;

    public LastNightSummarySnapshotter(Pantry pantry, Departures departures) {
        this.pantry = pantry;
        this.departures = departures;
    }

    public LastNightSummary snapshotLastNightSummary(int currentNight, ShiftSummary shiftSummary) {
        Servings servingsSnapshot = new Servings();
        pantry.addServingSnapshot(servingsSnapshot);
        Departures departuresSnapshot = new Departures();
        departuresSnapshot.addAllFrom(departures);
        ShiftSummary shiftSummarySnapshot = new ShiftSummary(
                shiftSummary.staffingPolicy(),
                shiftSummary.freshnessPolicy(),
                shiftSummary.houseKeeping(),
                pantry.summarizeReserves(),
                shiftSummary.resting(),
                shiftSummary.exhausted());
        return new LastNightSummary(currentNight, servingsSnapshot, departuresSnapshot, shiftSummarySnapshot);
    }
}
