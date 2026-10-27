package ca.ulaval.glo4002.consulate.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConsulateTest {

    private static final int NO_NIGHT_RECEIVED = 0;
    private static final int A_NIGHT = 3;
    private static final int A_RECEIVED_NIGHT = 7;
    private static final int AN_EARLIER_NIGHT = 4;
    private static final int A_LATER_NIGHT = 12;
    private static final NightLog A_NIGHT_LOG = new NightLog(A_NIGHT, new Facts());
    private static final NightLog A_RECEIVED_NIGHT_LOG = new NightLog(A_RECEIVED_NIGHT, new Facts());
    private static final NightLog ANOTHER_LOG_OF_THE_RECEIVED_NIGHT = new NightLog(A_RECEIVED_NIGHT, new Facts());
    private static final NightLog AN_EARLIER_NIGHT_LOG = new NightLog(AN_EARLIER_NIGHT, new Facts());
    private static final NightLog A_LATER_NIGHT_LOG = new NightLog(A_LATER_NIGHT, new Facts());

    private Consulate consulate;

    @BeforeEach
    void setUp() {
        consulate = new Consulate();
    }

    @Test
    void givenNoNightLogReceived_whenGettingLastReceivedNight_thenReturnsZero() {
        int lastReceivedNight = consulate.getLastReceivedNight();

        assertEquals(NO_NIGHT_RECEIVED, lastReceivedNight);
    }

    @Test
    void whenAddingNightLog_thenLastReceivedNightIsItsNight() {
        consulate.addNightLog(A_NIGHT_LOG);

        assertEquals(A_NIGHT, consulate.getLastReceivedNight());
    }

    @Test
    void givenAReceivedNight_whenAddingALaterNightLog_thenLastReceivedNightIsItsNight() {
        consulate.addNightLog(A_RECEIVED_NIGHT_LOG);

        consulate.addNightLog(A_LATER_NIGHT_LOG);

        assertEquals(A_LATER_NIGHT, consulate.getLastReceivedNight());
    }

    @Test
    void givenAReceivedNight_whenAddingAnEarlierNightLog_thenThrowsNightOutOfOrder() {
        consulate.addNightLog(A_RECEIVED_NIGHT_LOG);

        assertThrows(NightOutOfOrderException.class, () -> consulate.addNightLog(AN_EARLIER_NIGHT_LOG));
    }

    @Test
    void givenAReceivedNight_whenAddingTheSameNightLog_thenThrowsNightOutOfOrder() {
        consulate.addNightLog(A_RECEIVED_NIGHT_LOG);

        assertThrows(NightOutOfOrderException.class, () -> consulate.addNightLog(ANOTHER_LOG_OF_THE_RECEIVED_NIGHT));
    }

    @Test
    void givenAReceivedNight_whenAddingAnEarlierNightLog_thenLastReceivedNightIsUnchanged() {
        consulate.addNightLog(A_RECEIVED_NIGHT_LOG);

        assertThrows(NightOutOfOrderException.class, () -> consulate.addNightLog(AN_EARLIER_NIGHT_LOG));

        assertEquals(A_RECEIVED_NIGHT, consulate.getLastReceivedNight());
    }
}
