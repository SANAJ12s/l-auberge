package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.FeeUnit;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HearingReportTest {

    private static final int A_HEARING_NUMBER = 3;
    private static final List<Integer> NIGHTS_READ = List.of(4, 5);
    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int AN_ENTRY_QUOTA = 2;
    private static final int A_QUOTA_USED = 1;
    private static final int A_QUOTA_LOST = 1;
    private static final Piece A_FEE = new Piece(new BigDecimal("500.00"));
    private static final Piece ANOTHER_COLLECTED_AMOUNT = new Piece(new BigDecimal("250.01"));
    private static final Piece TOTAL_COLLECTED = new Piece(new BigDecimal("750.01"));
    private static final Piece NOTHING_COLLECTED = null;

    @Test
    void givenMutableLists_whenCreatingReport_thenKeepsSnapshotOfHearing() {
        List<Integer> nightsRead = new ArrayList<>(NIGHTS_READ);
        List<String> boardedTravellers = new ArrayList<>(List.of(AN_EXISTENCE_NUMBER));
        CrossingReport crossing = new CrossingReport(
                HomeDimension.SALARIA,
                LaneEntryType.PORTAL,
                AN_ENTRY_QUOTA,
                A_QUOTA_USED,
                A_QUOTA_LOST,
                boardedTravellers,
                A_FEE,
                FeeUnit.PER_TRAVELLER,
                A_FEE,
                A_FEE);
        List<CrossingReport> crossings = new ArrayList<>(List.of(crossing));

        HearingReport report = new HearingReport(A_HEARING_NUMBER, nightsRead, crossings);
        nightsRead.clear();
        boardedTravellers.clear();
        crossings.clear();

        assertEquals(NIGHTS_READ, report.nightsRead());
        assertEquals(List.of(AN_EXISTENCE_NUMBER), report.crossings().getFirst().boardedTravellers());
        assertEquals(List.of(crossing), report.crossings());
    }

    @Test
    void givenSeveralCrossings_whenGettingTotalCollected_thenSumsCollectedAmounts() {
        CrossingReport firstCrossing = createCrossing(HomeDimension.SALARIA, A_FEE);
        CrossingReport secondCrossing = createCrossing(HomeDimension.BOUCANIA, ANOTHER_COLLECTED_AMOUNT);
        HearingReport report = new HearingReport(
                A_HEARING_NUMBER, NIGHTS_READ, List.of(firstCrossing, secondCrossing));

        assertEquals(TOTAL_COLLECTED, report.totalCollected());
    }

    @Test
    void givenPaidAndUnpaidCrossings_whenGettingTotalCollected_thenSumsOnlyCollectedAmounts() {
        HearingReport report = new HearingReport(A_HEARING_NUMBER, NIGHTS_READ, List.of(
                createCrossing(HomeDimension.SALARIA, A_FEE),
                createCrossing(HomeDimension.HYLEE, NOTHING_COLLECTED),
                createCrossing(HomeDimension.BOUCANIA, ANOTHER_COLLECTED_AMOUNT)));

        assertEquals(TOTAL_COLLECTED, report.totalCollected());
    }

    @Test
    void givenNoCrossingCollectingFees_whenGettingTotalCollected_thenReturnsZero() {
        HearingReport report = new HearingReport(A_HEARING_NUMBER, NIGHTS_READ, List.of(
                createCrossing(HomeDimension.SALARIA, NOTHING_COLLECTED),
                createCrossing(HomeDimension.BOUCANIA, NOTHING_COLLECTED)));

        assertEquals(new Piece(BigDecimal.ZERO), report.totalCollected());
    }

    private CrossingReport createCrossing(HomeDimension dimension, Piece collected) {
        return new CrossingReport(
                dimension,
                LaneEntryType.PORTAL,
                AN_ENTRY_QUOTA,
                A_QUOTA_USED,
                A_QUOTA_LOST,
                List.of(AN_EXISTENCE_NUMBER),
                A_FEE,
                FeeUnit.PER_TRAVELLER,
                A_FEE,
                collected);
    }
}
