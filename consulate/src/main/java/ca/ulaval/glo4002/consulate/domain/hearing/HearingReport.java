package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public record HearingReport(int number, List<Integer> nightsRead, List<CrossingReport> crossings) {

    public HearingReport {
        nightsRead = List.copyOf(nightsRead);
        crossings = List.copyOf(crossings);
    }

    public BigDecimal totalCollected() {
        return crossings.stream()
                .map(CrossingReport::collected)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
