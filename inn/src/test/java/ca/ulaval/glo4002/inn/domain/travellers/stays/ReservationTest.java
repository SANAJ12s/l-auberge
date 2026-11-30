package ca.ulaval.glo4002.inn.domain.travellers.stays;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReservationTest {

    private static final int RESERVED_AT_NIGHT = 4;
    private static final int STAY_DURATION = 3;
    private static final boolean PRIVATE_ROOM = true;
    private static final boolean SHARED_ROOM = false;

    @Test
    void whenComputingPeriod_thenStartsTheNightAfterReservationForItsDuration() {
        Reservation reservation = new Reservation(RESERVED_AT_NIGHT, RoomPackage.COMFORT, STAY_DURATION, SHARED_ROOM);

        assertEquals(new StayPeriod(5, 7), reservation.period());
    }

    @Test
    void givenSharedRoom_whenComputingBaseRate_thenIsThePackageRate() {
        Reservation reservation = new Reservation(RESERVED_AT_NIGHT, RoomPackage.COMFORT, STAY_DURATION, SHARED_ROOM);

        assertEquals(RoomPackage.COMFORT.getPiecesPerNight(), reservation.baseNightlyRate());
    }

    @Test
    void givenPrivateRoom_whenComputingBaseRate_thenIsQuadrupled() {
        Reservation reservation = new Reservation(RESERVED_AT_NIGHT, RoomPackage.COMFORT, STAY_DURATION, PRIVATE_ROOM);

        Piece expected = RoomPackage.COMFORT.getPiecesPerNight().multiply(BigDecimal.valueOf(4));
        assertEquals(expected, reservation.baseNightlyRate());
    }
}
