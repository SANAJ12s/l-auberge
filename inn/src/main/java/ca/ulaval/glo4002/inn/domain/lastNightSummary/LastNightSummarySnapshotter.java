package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.interfaces.rest.LastNightSummary;

public class LastNightSummarySnapshotter {

    public LastNightSummary snapshotLastNightSummary(int currentNight, Pantry pantry, Departures departures,
            Shift shift) {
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
