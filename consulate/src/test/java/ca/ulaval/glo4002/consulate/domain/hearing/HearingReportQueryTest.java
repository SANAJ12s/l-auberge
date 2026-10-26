package ca.ulaval.glo4002.consulate.domain.hearing;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Consulate;

import static org.junit.jupiter.api.Assertions.assertThrows;

class HearingReportQueryTest {

    private final Consulate consulate = new Consulate();

    @Test
    void givenNoHearingHeld_whenGettingLastHearingReport_thenThrowsNoHearingHeldException() {
        assertThrows(NoHearingHeldException.class, consulate::getLastHearingReport);
    }
}
