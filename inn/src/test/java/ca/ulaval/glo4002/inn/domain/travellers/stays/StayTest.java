package ca.ulaval.glo4002.inn.domain.travellers.stays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StayTest {

    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.ROYAL;
    private static final StayDuration A_STAY_DURATION = new StayDuration(55);
    private static final Piece AN_AMOUNT = new Piece(225);
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final RoomNumber NO_ROOM = null;
    private static final ReservedAtNight A_RESERVED_AT_NIGHT = new ReservedAtNight(4);
    private static final RefusalReason NO_REFUSAL_REASON = null;
    private static final RefusalReason A_REFUSAL_REASON = RefusalReason.NO_COMPATIBLE_ROOM;
    private static final int THE_FIRST_NIGHT = A_RESERVED_AT_NIGHT.night() + 1;
    private static final int THE_LAST_NIGHT = THE_FIRST_NIGHT + A_STAY_DURATION.nights() - 1;
    private static final int THE_NIGHT_BEFORE_LAST = THE_LAST_NIGHT - 1;
    private static final int THE_NIGHT_AFTER_LAST = THE_LAST_NIGHT + 1;

    private Stay stay;

    @BeforeEach
    void setUp() {
        stay = new Stay(Status.BOOKED, A_RESERVED_AT_NIGHT, A_ROOM_PACKAGE, A_STAY_DURATION, A_ROOM_NUMBER,
                NO_REFUSAL_REASON);
    }

    @Test
    void whenAddNightlyFeeToBilledAmount_thenAddsNightlyFeeToBilledAmount() {
        stay.setTotalBilledAmount(AN_AMOUNT);

        stay.addNightlyFeeToBilledAmount();

        Piece expectedNightlyFee = AN_AMOUNT.add(A_ROOM_PACKAGE.getPiecesPerNight());
        assertEquals(expectedNightlyFee.getAmount(), stay.getTotalBilledAmount().getAmount());
    }

    @Test
    void givenBookedStayStartingAtFirstNight_whenCheckingIfItsFirstNight_thenHasStarted() {
        assertTrue(stay.startsAt(THE_FIRST_NIGHT));
    }

    @Test
    void givenBookedStay_whenCheckingItsReservationNight_thenItDoesNotStart() {
        assertFalse(stay.startsAt(A_RESERVED_AT_NIGHT.night()));
    }

    @Test
    void givenRefusedStay_whenCheckingTheNightAfterReservation_thenItDoesNotStart() {
        Stay refusedStay = new Stay(Status.REFUSED, A_RESERVED_AT_NIGHT, A_ROOM_PACKAGE, A_STAY_DURATION, NO_ROOM,
                A_REFUSAL_REASON);

        assertFalse(refusedStay.startsAt(THE_FIRST_NIGHT));
    }

    @Test
    void givenActiveStayEndingTonight_whenCheckingIfItsLastNight_thenHasNotEnded() {
        stay.setStatus(Status.ACTIVE);

        assertFalse(stay.endsAt(THE_LAST_NIGHT));
    }

    @Test
    void givenActiveStayEndingTonight_whenCheckingIfItsAfterLastNight_thenHasEnded() {
        stay.setStatus(Status.ACTIVE);

        assertTrue(stay.endsAt(THE_NIGHT_AFTER_LAST));
    }

    @Test
    void givenActiveStay_whenCheckingTheNightBeforeItsLast_thenItDoesNotEnd() {
        stay.setStatus(Status.ACTIVE);

        assertFalse(stay.endsAt(THE_NIGHT_BEFORE_LAST));
    }

    @Test
    void givenActiveStay_whenCheckingItsFirstNight_thenTheNightIsSpent() {
        stay.setStatus(Status.ACTIVE);

        assertTrue(stay.hasSpentNight(THE_FIRST_NIGHT));
    }

    @Test
    void givenEndedStay_whenCheckingTheNightAfterItsLast_thenTheNightWasNotSpent() {
        stay.setStatus(Status.ENDED);

        assertFalse(stay.hasSpentNight(THE_NIGHT_AFTER_LAST));
    }

    @Test
    void givenBookedStay_whenCheckingItsFirstNight_thenTheNightIsNotSpentYet() {
        assertFalse(stay.hasSpentNight(THE_FIRST_NIGHT));
    }
}
