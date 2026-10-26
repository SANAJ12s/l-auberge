package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HearingReportTest {

    @Test
    void givenMutableLists_whenCreatingReport_thenKeepsSnapshotOfHearing() {
        List<Integer> nightsRead = new ArrayList<>(List.of(4, 5));
        List<String> boardedTravellers = new ArrayList<>(List.of("EX-01"));
        CrossingReport crossing = new CrossingReport(
                Dimension.SALARIA,
                2,
                1,
                1,
                boardedTravellers,
                new BigDecimal("500.00"),
                new BigDecimal("500.00"),
                new BigDecimal("500.00"));
        List<CrossingReport> crossings = new ArrayList<>(List.of(crossing));

        HearingReport report = new HearingReport(3, nightsRead, crossings, new BigDecimal("500.00"));
        nightsRead.clear();
        boardedTravellers.clear();
        crossings.clear();

        assertEquals(List.of(4, 5), report.nightsRead());
        assertEquals(List.of("EX-01"), report.crossings().getFirst().boardedTravellers());
        assertEquals(1, report.crossings().size());
    }
}
