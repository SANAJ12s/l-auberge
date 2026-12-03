package ca.ulaval.glo4002.consulate.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsulateStatusQueryTest {

    private static final int INITIAL_NIGHT = 0;
    private static final int AN_EARLIER_NIGHT = 2;
    private static final int LAST_RECEIVED_NIGHT = 7;

    private final Consulate consulate = new Consulate();

    @Test
    void givenNoNightLog_whenGettingStatus_thenLastReceivedNightIsZero() {
        ConsulateStatus status = consulate.getStatus();

        assertEquals(INITIAL_NIGHT, status.lastReceivedNight());
    }

    @Test
    void givenNightLogs_whenGettingStatus_thenLastReceivedNightIsTheHighestNight() {
        consulate.addNightLog(new NightLog(AN_EARLIER_NIGHT, new FactArchive()));
        consulate.addNightLog(new NightLog(LAST_RECEIVED_NIGHT, new FactArchive()));

        ConsulateStatus status = consulate.getStatus();

        assertEquals(LAST_RECEIVED_NIGHT, status.lastReceivedNight());
    }
}
