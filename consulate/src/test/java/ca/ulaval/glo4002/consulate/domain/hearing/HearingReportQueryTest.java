package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.Facts;
import ca.ulaval.glo4002.consulate.domain.NightLog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HearingReportQueryTest {

    private static final int FIRST_HEARING = 1;
    private static final int SECOND_HEARING = 2;
    private static final int FIRST_NIGHT = 3;
    private static final int SECOND_NIGHT = 7;
    private static final List<Integer> READ_NIGHTS = List.of(FIRST_NIGHT, SECOND_NIGHT);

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
        assertEquals(BigDecimal.ZERO, report.totalCollected());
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
}
