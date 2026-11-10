package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.DepartureFact;
import ca.ulaval.glo4002.consulate.domain.Facts;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;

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
    private static final Species A_SPECIES = Species.MENHIR;

    private static final String FIRST_PORTAL_TRAVELLER = "EX-P1";
    private static final String SECOND_PORTAL_TRAVELLER = "EX-P2";
    private static final String WAITING_PORTAL_TRAVELLER = "EX-P3";
    private static final String CURRENT_TRAVELLER = "EX-C1";
    private static final String OTHER_DIMENSION_TRAVELLER = "EX-B1";
    private static final int A_MASS_KG = 75;
    private static final int CURRENT_TRAVELLER_MASS_KG = 120;
    private static final int PORTAL_QUOTA = 2;
    private static final int CURRENT_QUOTA = 200;
    private static final int OTHER_DIMENSION_PORTAL_QUOTA = 5;
    private static final int EXPECTED_OTHER_DIMENSION_PORTAL_QUOTA_LOST = 4;
    private static final Piece PORTAL_FEE = new Piece(new BigDecimal("100.00"));
    private static final Piece CURRENT_FEE = new Piece(new BigDecimal("1000.00"));
    private static final Piece OTHER_DIMENSION_PORTAL_FEE = new Piece(new BigDecimal("30.00"));
    private static final Piece EXPECTED_PORTAL_FEE_PER_UNIT = new Piece(new BigDecimal("50.00"));
    private static final Piece EXPECTED_CURRENT_FEE_PER_UNIT = new Piece(new BigDecimal("8.33"));
    private static final Piece EXPECTED_CURRENT_COLLECTED = new Piece(new BigDecimal("999.60"));
    private static final Piece EXPECTED_TOTAL_COLLECTED = new Piece(new BigDecimal("1129.60"));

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
        consulate.addNightLog(new NightLog(FIRST_NIGHT, new Facts()));
        consulate.addNightLog(new NightLog(SECOND_NIGHT, new Facts()));

        consulate.executeHearing();

        assertEquals(READ_NIGHTS, consulate.getLastHearingReport().nightsRead());
    }

    @Test
    void givenPreviouslyReadNightLogs_whenExecutingAnotherHearing_thenReportContainsNoReadNights() {
        consulate.addNightLog(new NightLog(FIRST_NIGHT, new Facts()));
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
        Facts facts = new Facts();
        facts.addFact(new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.SALARIA, 75, A_SPECIES));
        facts.addFact(new DepartureFact(AN_EXISTENCE_NUMBER));
        consulate.addNightLog(new NightLog(FIRST_NIGHT, facts));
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

    private Lanes createLanes() {
        return new Lanes(List.of(
                new Lane(
                        LaneEntryType.CONVOY,
                        new EntryRules(AN_ENTRY_QUOTA, A_CROSSING_FEE))));
    }
}
