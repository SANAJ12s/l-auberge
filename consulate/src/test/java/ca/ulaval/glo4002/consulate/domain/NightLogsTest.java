package ca.ulaval.glo4002.consulate.domain;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NightLogsTest {

    private static final int NO_NIGHT_RECEIVED = 0;
    private static final int AN_EARLIER_NIGHT = 2;
    private static final int A_RECEIVED_NIGHT = 4;
    private static final int A_LATER_NIGHT = 7;
    private static final NightLog AN_EARLIER_NIGHT_LOG = new NightLog(AN_EARLIER_NIGHT, new Facts());
    private static final NightLog A_RECEIVED_NIGHT_LOG = new NightLog(A_RECEIVED_NIGHT, new Facts());
    private static final NightLog ANOTHER_LOG_OF_THE_RECEIVED_NIGHT = new NightLog(A_RECEIVED_NIGHT, new Facts());
    private static final NightLog A_LATER_NIGHT_LOG = new NightLog(A_LATER_NIGHT, new Facts());

    private NightLogs nightLogs;

    @BeforeEach
    void setUp() {
        nightLogs = new NightLogs();
    }

    @Test
    void givenNoNightLog_whenGettingLastReceivedNight_thenReturnsZero() {
        assertEquals(NO_NIGHT_RECEIVED, nightLogs.getLastReceivedNight());
    }

    @Test
    void givenAReceivedNight_whenReceivingALaterNightLog_thenLastReceivedNightIsItsNight() {
        nightLogs.receive(A_RECEIVED_NIGHT_LOG);

        nightLogs.receive(A_LATER_NIGHT_LOG);

        assertEquals(A_LATER_NIGHT, nightLogs.getLastReceivedNight());
    }

    @Test
    void givenAReceivedNight_whenReceivingTheSameNight_thenThrowsNightOutOfOrder() {
        nightLogs.receive(A_RECEIVED_NIGHT_LOG);

        assertThrows(NightOutOfOrderException.class, () -> nightLogs.receive(ANOTHER_LOG_OF_THE_RECEIVED_NIGHT));
    }

    @Test
    void givenAReceivedNight_whenReceivingAnEarlierNight_thenThrowsNightOutOfOrder() {
        nightLogs.receive(A_RECEIVED_NIGHT_LOG);

        assertThrows(NightOutOfOrderException.class, () -> nightLogs.receive(AN_EARLIER_NIGHT_LOG));
    }

    @Test
    void givenAReceivedNight_whenAnEarlierNightIsRefused_thenItIsNotStacked() {
        nightLogs.receive(A_RECEIVED_NIGHT_LOG);

        assertThrows(NightOutOfOrderException.class, () -> nightLogs.receive(AN_EARLIER_NIGHT_LOG));

        assertEquals(List.of(A_RECEIVED_NIGHT_LOG), nightLogs.toList());
    }

    @Test
    void givenUnorderedNightLogs_whenGettingUnreadNightLogs_thenReturnsLaterNightsSortedByNight() {
        NightLogs restoredNightLogs = new NightLogs(
                List.of(A_LATER_NIGHT_LOG, AN_EARLIER_NIGHT_LOG, A_RECEIVED_NIGHT_LOG));

        List<NightLog> unreadNightLogs = restoredNightLogs.getUnreadAfter(AN_EARLIER_NIGHT);

        assertEquals(List.of(A_RECEIVED_NIGHT_LOG, A_LATER_NIGHT_LOG), unreadNightLogs);
    }

    @Test
    void whenGettingNightLogs_thenReturnedListCannotBeModified() {
        List<NightLog> returnedNightLogs = nightLogs.toList();

        assertThrows(UnsupportedOperationException.class, () -> returnedNightLogs.add(A_RECEIVED_NIGHT_LOG));
    }

    @Test
    void givenACopy_whenTheCopyReceivesANightLog_thenTheOriginalDoesNotHaveIt() {
        nightLogs.receive(A_RECEIVED_NIGHT_LOG);
        NightLogs copy = nightLogs.copy();

        copy.receive(A_LATER_NIGHT_LOG);

        assertEquals(List.of(A_RECEIVED_NIGHT_LOG), nightLogs.toList());
    }
}
