package ca.ulaval.glo4002.inn.domain.travellers.stays;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.diet.HerbivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.HalfBoardAmenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.SetMenuAmenity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StayTest {

    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.ROYAL;
    private static final int A_STAY_DURATION = 55;
    private static final Piece AN_AMOUNT = new Piece(new BigDecimal(225.00));
    private static final Piece PRIVATE_COMFORT_RATE_WITH_SET_MENU_AND_HALF_BOARD = new Piece(BigDecimal.valueOf(512));
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final RoomNumber NO_ROOM = null;
    private static final int A_RESERVED_AT_NIGHT = 4;
    private static final StayRefusal NO_REFUSAL_REASON = null;
    private static final StayRefusal A_REFUSAL_REASON = StayRefusal.NO_COMPATIBLE_ROOM;
    private static final int THE_FIRST_NIGHT = A_RESERVED_AT_NIGHT + 1;
    private static final int THE_LAST_NIGHT = THE_FIRST_NIGHT + A_STAY_DURATION - 1;
    private static final int THE_NIGHT_BEFORE_LAST = THE_LAST_NIGHT - 1;
    private static final int THE_NIGHT_AFTER_LAST = THE_LAST_NIGHT + 1;
    private static final Meal A_MEAL = new Meal(3, new HerbivoreDiet());
    private static final boolean PRIVATE_ROOM = true;
    private static final boolean SHARED_ROOM = false;

    private Stay stay;

    @BeforeEach
    void setUp() {
        stay = new Stay(Status.BOOKED, A_RESERVED_AT_NIGHT, A_ROOM_PACKAGE, A_STAY_DURATION, A_ROOM_NUMBER,
                NO_REFUSAL_REASON);
    }

    @Test
    void whenAddNightlyFeeToBilledAmount_thenAddsNightlyFeeToBilledAmount() {
        Stay stay = new Stay(Status.BOOKED, A_RESERVED_AT_NIGHT, A_ROOM_PACKAGE, A_STAY_DURATION, A_ROOM_NUMBER,
                THE_FIRST_NIGHT, THE_LAST_NIGHT, NO_REFUSAL_REASON, AN_AMOUNT, null, List.of(), SHARED_ROOM);

        stay.addNightlyFeeToBilledAmount(THE_FIRST_NIGHT);

        Piece expectedNightlyFee = AN_AMOUNT.add(A_ROOM_PACKAGE.getPiecesPerNight());
        assertEquals(expectedNightlyFee.getAmount(), stay.getTotalBilledAmount().getAmount());
    }

    @Test
    void givenPrivateStayWithAmenities_whenBillingNight_thenMultipliesBaseRateBeforeAmenities() {
        Stay privateStay = new Stay(Status.BOOKED, A_RESERVED_AT_NIGHT, RoomPackage.COMFORT, A_STAY_DURATION,
                A_ROOM_NUMBER, NO_REFUSAL_REASON, PRIVATE_ROOM);
        privateStay.subscribeAmenity(new SetMenuAmenity(), A_RESERVED_AT_NIGHT);
        privateStay.subscribeAmenity(new HalfBoardAmenity(), A_RESERVED_AT_NIGHT);

        privateStay.addNightlyFeeToBilledAmount(THE_FIRST_NIGHT);

        assertEquals(PRIVATE_COMFORT_RATE_WITH_SET_MENU_AND_HALF_BOARD, privateStay.getTotalBilledAmount());
    }

    @Test
    void givenBookedStayStartingAtFirstNight_whenCheckingIfItsFirstNight_thenHasStarted() {
        assertTrue(stay.startsAt(THE_FIRST_NIGHT));
    }

    @Test
    void givenBookedStay_whenCheckingItsReservationNight_thenItDoesNotStart() {
        assertFalse(stay.startsAt(A_RESERVED_AT_NIGHT));
    }

    @Test
    void givenRefusedStay_whenCheckingTheNightAfterReservation_thenItDoesNotStart() {
        Stay refusedStay = new Stay(Status.REFUSED, A_RESERVED_AT_NIGHT, A_ROOM_PACKAGE, A_STAY_DURATION, NO_ROOM,
                A_REFUSAL_REASON);

        assertFalse(refusedStay.startsAt(THE_FIRST_NIGHT));
    }

    @Test
    void givenActiveStayEndingTonight_whenCheckingIfItsLastNight_thenHasEnded() {
        stay.activate();

        assertTrue(stay.endsAt(THE_LAST_NIGHT));
    }

    @Test
    void givenActiveStayEndingTonight_whenCheckingIfItsAfterLastNight_thenHasEnded() {
        stay.activate();

        assertTrue(stay.endsAt(THE_NIGHT_AFTER_LAST));
    }

    @Test
    void givenActiveStay_whenCheckingTheNightBeforeItsLast_thenItDoesNotEnd() {
        stay.activate();

        assertFalse(stay.endsAt(THE_NIGHT_BEFORE_LAST));
    }

    @Test
    void givenActiveStay_whenCheckingItsFirstNight_thenTheNightIsSpent() {
        stay.activate();

        assertTrue(stay.hasSpentNight(THE_FIRST_NIGHT));
    }

    @Test
    void givenEndedStay_whenCheckingTheNightAfterItsLast_thenTheNightWasNotSpent() {
        stay.end();

        assertFalse(stay.hasSpentNight(THE_NIGHT_AFTER_LAST));
    }

    @Test
    void givenBookedStay_whenCheckingItsFirstNight_thenTheNightIsNotSpentYet() {
        assertFalse(stay.hasSpentNight(THE_FIRST_NIGHT));
    }

    @Test
    void givenNoMealServedYet_whenCheckingLastMeal_thenItIsUnknown() {
        assertNull(stay.getLastMealSatisfied());
    }

    @Test
    void whenRecordingASatisfiedMeal_thenLastMealIsSatisfied() {
        stay.recordMeal(true);

        assertTrue(stay.getLastMealSatisfied());
    }

    @Test
    void whenRecordingAnUnsatisfiedMeal_thenLastMealIsNotSatisfied() {
        stay.recordMeal(false);

        assertFalse(stay.getLastMealSatisfied());
    }

    @Test
    void givenBookedStay_whenSubscribeAmenity_thenAmenityAppliesFromItsFirstNight() {
        stay.subscribeAmenity(new SetMenuAmenity(), A_RESERVED_AT_NIGHT);

        assertEquals(A_MEAL.withOneMorePortion(), stay.applyAmenities(THE_FIRST_NIGHT, A_MEAL));
    }

    @Test
    void givenActiveStay_whenSubscribeAmenity_thenAmenityDoesNotApplyThatNight() {
        stay.activate();

        stay.subscribeAmenity(new SetMenuAmenity(), THE_FIRST_NIGHT);

        assertEquals(A_MEAL, stay.applyAmenities(THE_FIRST_NIGHT, A_MEAL));
    }

    @Test
    void givenActiveStay_whenSubscribeAmenity_thenAmenityAppliesFromTheNextNight() {
        stay.activate();

        stay.subscribeAmenity(new SetMenuAmenity(), THE_FIRST_NIGHT);

        assertEquals(A_MEAL.withOneMorePortion(), stay.applyAmenities(THE_FIRST_NIGHT + 1, A_MEAL));
    }
}
