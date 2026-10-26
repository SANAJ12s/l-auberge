package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.util.List;

public record HearingReport(
        int number, List<Integer> nightsRead, List<CrossingReport> crossings, BigDecimal totalCollected) {

    public HearingReport {
        nightsRead = List.copyOf(nightsRead);
        crossings = List.copyOf(crossings);
    }
}
