package ca.ulaval.glo4002.consulate.domain;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NightLogArchiveTest {

    private static final int NO_NIGHT_RECEIVED = 0;
    private static final int AN_EARLIER_NIGHT = 2;
    private static final int A_RECEIVED_NIGHT = 4;
    private static final int A_LATER_NIGHT = 7;
    private static final NightLog AN_EARLIER_NIGHT_LOG = new NightLog(AN_EARLIER_NIGHT, new FactArchive());
    private static final NightLog A_RECEIVED_NIGHT_LOG = new NightLog(A_RECEIVED_NIGHT, new FactArchive());
    private static final NightLog ANOTHER_LOG_OF_THE_RECEIVED_NIGHT = new NightLog(A_RECEIVED_NIGHT, new FactArchive());
    private static final NightLog A_LATER_NIGHT_LOG = new NightLog(A_LATER_NIGHT, new FactArchive());

    private NightLogArchive nightLogArchive;

    @BeforeEach
    void setUp() {
        nightLogArchive = new NightLogArchive();
    }

    @Test
    void givenNoNightLog_whenGettingLastReceivedNight_thenReturnsZero() {
        assertEquals(NO_NIGHT_RECEIVED, nightLogArchive.getLastReceivedNight());
    }

    @Test
    void givenAReceivedNight_whenReceivingALaterNightLog_thenLastReceivedNightIsItsNight() {
        nightLogArchive.receive(A_RECEIVED_NIGHT_LOG);

        nightLogArchive.receive(A_LATER_NIGHT_LOG);

        assertEquals(A_LATER_NIGHT, nightLogArchive.getLastReceivedNight());
    }

    @Test
    void givenAReceivedNight_whenReceivingTheSameNight_thenThrowsNightOutOfOrder() {
        nightLogArchive.receive(A_RECEIVED_NIGHT_LOG);

        assertThrows(NightOutOfOrderException.class, () -> nightLogArchive.receive(ANOTHER_LOG_OF_THE_RECEIVED_NIGHT));
    }

    @Test
    void givenAReceivedNight_whenReceivingAnEarlierNight_thenThrowsNightOutOfOrder() {
        nightLogArchive.receive(A_RECEIVED_NIGHT_LOG);

        assertThrows(NightOutOfOrderException.class, () -> nightLogArchive.receive(AN_EARLIER_NIGHT_LOG));
    }

    @Test
    void givenAReceivedNight_whenAnEarlierNightIsRefused_thenItIsNotStacked() {
        nightLogArchive.receive(A_RECEIVED_NIGHT_LOG);

        assertThrows(NightOutOfOrderException.class, () -> nightLogArchive.receive(AN_EARLIER_NIGHT_LOG));

        assertEquals(List.of(A_RECEIVED_NIGHT_LOG), nightLogArchive.toList());
    }

    @Test
    void givenUnorderedNightLogs_whenGettingUnreadNightLogs_thenReturnsLaterNightsSortedByNight() {
        NightLogArchive restoredNightLogArchive = new NightLogArchive(
                List.of(A_LATER_NIGHT_LOG, AN_EARLIER_NIGHT_LOG, A_RECEIVED_NIGHT_LOG));

        List<NightLog> unreadNightLogs = restoredNightLogArchive.getUnreadAfter(AN_EARLIER_NIGHT);

        assertEquals(List.of(A_RECEIVED_NIGHT_LOG, A_LATER_NIGHT_LOG), unreadNightLogs);
    }

    @Test
    void whenGettingNightLogs_thenReturnedListCannotBeModified() {
        List<NightLog> returnedNightLogs = nightLogArchive.toList();

        assertThrows(UnsupportedOperationException.class, () -> returnedNightLogs.add(A_RECEIVED_NIGHT_LOG));
    }

    @Test
    void givenACopy_whenTheCopyReceivesANightLog_thenTheOriginalDoesNotHaveIt() {
        nightLogArchive.receive(A_RECEIVED_NIGHT_LOG);
        NightLogArchive copy = nightLogArchive.copy();

        copy.receive(A_LATER_NIGHT_LOG);

        assertEquals(List.of(A_RECEIVED_NIGHT_LOG), nightLogArchive.toList());
    }
}
