package ca.ulaval.glo4002.inn.domain.travellers.stays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReservationTest {

    private static final int A_RESERVED_AT_NIGHT = 33;
    private static final StayDuration A_STAY_DURATION = new StayDuration(1112);

    private Reservation reservation;

    @BeforeEach
    void setUp() {
        reservation = new Reservation(A_RESERVED_AT_NIGHT, A_STAY_DURATION);
    }

    @Test
    void whenfindFirstNight_thenReturnsReservedAtNightPlus1() {
        int foundFirstNight = reservation.findFirstNight();

        int expectedFirstNight = A_RESERVED_AT_NIGHT + 1;
        assertEquals(expectedFirstNight, foundFirstNight);
    }

    @Test
    void whenfindLastNight_thenReturnsReservedAtNightPlusStayDurationPlus1() {
        int foundLastNight = reservation.findLastNight();

        int expectedLastNight = A_RESERVED_AT_NIGHT + A_STAY_DURATION.nights() + 1;
        assertEquals(expectedLastNight, foundLastNight);
    }
}
