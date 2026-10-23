package ca.ulaval.glo4002.consulate.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsulateStatusQueryTest {

    private final Consulate consulate = new Consulate();

    @Test
    void givenNoNightLog_whenGettingStatus_thenLastReceivedNightIsZero() {
        ConsulateStatus status = consulate.getStatus();

        assertEquals(0, status.lastReceivedNight());
    }

    @Test
    void givenNightLogs_whenGettingStatus_thenLastReceivedNightIsTheHighestNight() {
        consulate.addNightLog(new NightLog(2, new Facts()));
        consulate.addNightLog(new NightLog(7, new Facts()));

        ConsulateStatus status = consulate.getStatus();

        assertEquals(7, status.lastReceivedNight());
    }
}
