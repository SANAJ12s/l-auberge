package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.DepartureFact;
import ca.ulaval.glo4002.consulate.domain.FactArchive;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStation;
import ca.ulaval.glo4002.consulate.domain.species.Menhir;
import ca.ulaval.glo4002.consulate.domain.species.Species;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HearingReportQueryTest {

    private static final int FIRST_HEARING = 1;
    private static final int SECOND_HEARING = 2;
    private static final int FIRST_NIGHT = 3;
    private static final int SECOND_NIGHT = 7;
    private static final List<Integer> READ_NIGHTS = List.of(FIRST_NIGHT, SECOND_NIGHT);
    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int AN_ENTRY_QUOTA = 2;
    private static final Piece A_CROSSING_FEE = new Piece(new BigDecimal("100.00"));
    private static final Species A_SPECIES = new Menhir();

    private final Consulate consulate = new Consulate();

    @Test
    void givenNoHearingHeld_whenGettingLastHearingReport_thenThrowsNoHearingHeldException() {
        assertThrows(NoHearingHeldException.class, consulate::getLastHearingReport);
    }

    @Test
    void whenExecutingFirstHearing_thenCreatesEmptyHearingReport() {
        consulate.executeHearing();

        HearingReport report = consulate.getLastHearingReport();

        assertEquals(FIRST_HEARING, report.number());
        assertEquals(List.of(), report.nightsRead());
        assertEquals(List.of(), report.crossings());
        assertEquals(new Piece(BigDecimal.ZERO), report.totalCollected());
    }

    @Test
    void givenUnreadNightLogs_whenExecutingHearing_thenReportContainsReadNights() {
        consulate.addNightLog(new NightLog(FIRST_NIGHT, new FactArchive()));
        consulate.addNightLog(new NightLog(SECOND_NIGHT, new FactArchive()));

        consulate.executeHearing();

        assertEquals(READ_NIGHTS, consulate.getLastHearingReport().nightsRead());
    }

    @Test
    void givenPreviouslyReadNightLogs_whenExecutingAnotherHearing_thenReportContainsNoReadNights() {
        consulate.addNightLog(new NightLog(FIRST_NIGHT, new FactArchive()));
        consulate.executeHearing();

        consulate.executeHearing();

        HearingReport report = consulate.getLastHearingReport();
        assertEquals(SECOND_HEARING, report.number());
        assertEquals(List.of(), report.nightsRead());
    }

    @Test
    void givenConfiguredDimensionWithoutReadyTraveller_whenExecutingHearing_thenReportsEmptyCrossing() {
        consulate.submitRules(
                HomeDimension.SALARIA,
                createLanes());

        consulate.executeHearing();

        CrossingReport crossing = consulate.getLastHearingReport().crossings().getFirst();
        assertAll(
                () -> assertEquals(HomeDimension.SALARIA, crossing.dimension()),
                () -> assertEquals(0, crossing.quotaUsed()),
                () -> assertEquals(AN_ENTRY_QUOTA, crossing.quotaLost()),
                () -> assertNull(crossing.feePerUnit()),
                () -> assertNull(crossing.collected()));
    }

    @Test
    void givenReadyTravellerFromConfiguredDimension_whenExecutingHearing_thenIncludesTravellerInCrossing() {
        FactArchive factArchive = new FactArchive();
        factArchive.addFact(new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.SALARIA, 75, A_SPECIES));
        factArchive.addFact(new DepartureFact(AN_EXISTENCE_NUMBER));
        consulate.addNightLog(new NightLog(FIRST_NIGHT, factArchive));
        consulate.submitRules(
                HomeDimension.SALARIA,
                createLanes());

        consulate.executeHearing();

        CrossingReport crossing = consulate.getLastHearingReport().crossings().getFirst();
        assertAll(
                () -> assertEquals(List.of(AN_EXISTENCE_NUMBER), crossing.boardedTravellers()),
                () -> assertEquals(1, crossing.quotaUsed()),
                () -> assertEquals(new Piece(new BigDecimal("100.00")), crossing.feePerUnit()),
                () -> assertEquals(new Piece(new BigDecimal("100.00")), crossing.collected()));
    }

    private LaneStation createLanes() {
        return new LaneStation(List.of(
                new Lane(
                        LaneEntryType.CONVOY,
                        new EntryRules(AN_ENTRY_QUOTA, A_CROSSING_FEE))));
    }
}
