package ca.ulaval.glo4002.inn.domain.travellers.stays;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Portion;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.HerbivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.ChosenDietAmenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.HalfBoardAmenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.SetMenuAmenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.BookedState;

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
    private static final RoomNumber ANOTHER_ROOM_NUMBER = new RoomNumber(2);
    private static final int A_RESERVED_AT_NIGHT = 4;
    private static final StayRefusal A_REFUSAL_REASON = StayRefusal.NO_COMPATIBLE_ROOM;
    private static final int THE_FIRST_NIGHT = A_RESERVED_AT_NIGHT + 1;
    private static final int THE_LAST_NIGHT = THE_FIRST_NIGHT + A_STAY_DURATION - 1;
    private static final int THE_NIGHT_BEFORE_LAST = THE_LAST_NIGHT - 1;
    private static final int THE_NIGHT_AFTER_LAST = THE_LAST_NIGHT + 1;
    private static final Meal A_MEAL = new Meal(3, new HerbivoreDiet());
    private static final boolean PRIVATE_ROOM = true;
    private static final boolean SHARED_ROOM = false;
    private static final ExistenceNumber AN_EXISTENCE_NUMBER = new ExistenceNumber("EX-4417-Q");
    private static final Reservation A_RESERVATION = new Reservation(A_RESERVED_AT_NIGHT, A_ROOM_PACKAGE,
            A_STAY_DURATION, SHARED_ROOM);
    private static final Reservation A_PRIVATE_COMFORT_RESERVATION = new Reservation(A_RESERVED_AT_NIGHT,
            RoomPackage.COMFORT, A_STAY_DURATION, PRIVATE_ROOM);

    private Stay stay;

    @BeforeEach
    void setUp() {
        stay = Stay.booked(A_RESERVATION, A_ROOM_NUMBER);
    }

    @Test
    void whenAddNightlyFeeToBilledAmount_thenAddsNightlyFeeToBilledAmount() {
        Stay stay = new Stay(A_RESERVATION, new BookedState(new StayPeriod(THE_FIRST_NIGHT, THE_LAST_NIGHT)),
                A_ROOM_NUMBER, AN_AMOUNT, null, List.of());

        stay.addNightlyFeeToBilledAmount(THE_FIRST_NIGHT);

        Piece expectedNightlyFee = AN_AMOUNT.add(A_ROOM_PACKAGE.getPiecesPerNight());
        assertEquals(expectedNightlyFee.getAmount(), stay.getTotalBilledAmount().getAmount());
    }

    @Test
    void givenPrivateStayWithAmenities_whenBillingNight_thenMultipliesBaseRateBeforeAmenities() {
        Stay privateStay = Stay.booked(A_PRIVATE_COMFORT_RESERVATION, A_ROOM_NUMBER);
        privateStay.subscribeAmenity(new SetMenuAmenity(), A_RESERVED_AT_NIGHT);
        privateStay.subscribeAmenity(new HalfBoardAmenity(), A_RESERVED_AT_NIGHT);

        privateStay.addNightlyFeeToBilledAmount(THE_FIRST_NIGHT);

        assertEquals(PRIVATE_COMFORT_RATE_WITH_SET_MENU_AND_HALF_BOARD, privateStay.getTotalBilledAmount());
    }

    @Test
    void whenBooked_thenIsBookedForTheNightsAfterReservation() {
        assertEquals(Status.BOOKED, stay.getStatus());
        assertEquals(THE_FIRST_NIGHT, stay.getFirstNight());
        assertEquals(THE_LAST_NIGHT, stay.getLastNight());
        assertNull(stay.getRefusalReason());
    }

    @Test
    void whenRefused_thenHasItsReasonAndNoNightsNorRoom() {
        Stay refusedStay = Stay.refused(A_RESERVATION, A_REFUSAL_REASON);

        assertEquals(Status.REFUSED, refusedStay.getStatus());
        assertEquals(A_REFUSAL_REASON, refusedStay.getRefusalReason());
        assertNull(refusedStay.getFirstNight());
        assertNull(refusedStay.getLastNight());
        assertNull(refusedStay.getRoomNumber());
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
        Stay refusedStay = Stay.refused(A_RESERVATION, A_REFUSAL_REASON);

        assertFalse(refusedStay.startsAt(THE_FIRST_NIGHT));
    }

    @Test
    void givenBookedStay_whenActivate_thenIsActive() {
        stay.activate();

        assertEquals(Status.ACTIVE, stay.getStatus());
    }

    @Test
    void givenActiveStay_whenEnd_thenIsEnded() {
        stay.activate();

        stay.end();

        assertEquals(Status.ENDED, stay.getStatus());
    }

    @Test
    void givenBookedStay_whenEnd_thenStaysBooked() {
        stay.end();

        assertEquals(Status.BOOKED, stay.getStatus());
    }

    @Test
    void givenRefusedStay_whenActivate_thenStaysRefused() {
        Stay refusedStay = Stay.refused(A_RESERVATION, A_REFUSAL_REASON);

        refusedStay.activate();

        assertEquals(Status.REFUSED, refusedStay.getStatus());
    }

    @Test
    void givenEndedStay_whenActivate_thenStaysEnded() {
        stay.activate();
        stay.end();

        stay.activate();

        assertEquals(Status.ENDED, stay.getStatus());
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
    void givenActiveStay_whenEndingEarly_thenItsLastNightIsThatNight() {
        stay.activate();

        stay.endStayEarly(THE_FIRST_NIGHT);

        assertEquals(THE_FIRST_NIGHT, stay.getLastNight());
        assertTrue(stay.endsAt(THE_FIRST_NIGHT));
    }

    @Test
    void givenActiveStay_whenCheckingItsLastNight_thenItIsTheLastNight() {
        stay.activate();

        assertTrue(stay.isLastNight(THE_LAST_NIGHT));
        assertFalse(stay.isLastNight(THE_NIGHT_BEFORE_LAST));
    }

    @Test
    void givenRefusedStay_whenCheckingANight_thenItIsNeverTheLastNight() {
        Stay refusedStay = Stay.refused(A_RESERVATION, A_REFUSAL_REASON);

        assertFalse(refusedStay.isLastNight(THE_LAST_NIGHT));
    }

    @Test
    void givenActiveStay_whenCheckingItsFirstNight_thenTheNightIsSpent() {
        stay.activate();

        assertTrue(stay.hasSpentNight(THE_FIRST_NIGHT));
    }

    @Test
    void givenEndedStay_whenCheckingItsLastNight_thenTheNightWasSpent() {
        stay.activate();
        stay.end();

        assertTrue(stay.hasSpentNight(THE_LAST_NIGHT));
    }

    @Test
    void givenEndedStay_whenCheckingTheNightAfterItsLast_thenTheNightWasNotSpent() {
        stay.activate();
        stay.end();

        assertFalse(stay.hasSpentNight(THE_NIGHT_AFTER_LAST));
    }

    @Test
    void givenBookedStay_whenCheckingItsFirstNight_thenTheNightIsNotSpentYet() {
        assertFalse(stay.hasSpentNight(THE_FIRST_NIGHT));
    }

    @Test
    void givenActiveStay_whenMoveTo_thenRoomNumberChanges() {
        stay.activate();

        stay.moveTo(ANOTHER_ROOM_NUMBER);

        assertEquals(ANOTHER_ROOM_NUMBER, stay.getRoomNumber());
    }

    @Test
    void givenBookedStay_whenMoveTo_thenRoomNumberChanges() {
        stay.moveTo(ANOTHER_ROOM_NUMBER);

        assertEquals(ANOTHER_ROOM_NUMBER, stay.getRoomNumber());
    }

    @Test
    void givenEndedStay_whenMoveTo_thenRoomNumberDoesNotChange() {
        stay.activate();
        stay.end();

        stay.moveTo(ANOTHER_ROOM_NUMBER);

        assertEquals(A_ROOM_NUMBER, stay.getRoomNumber());
    }

    @Test
    void givenRefusedStay_whenMoveTo_thenStillHasNoRoom() {
        Stay refusedStay = Stay.refused(A_RESERVATION, A_REFUSAL_REASON);

        refusedStay.moveTo(ANOTHER_ROOM_NUMBER);

        assertNull(refusedStay.getRoomNumber());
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

    @Test
    void givenNoAmenities_whenBreakdown_thenFinalValuesAreBaseValues() {
        StayBreakdown breakdown = stay.breakdown(AN_EXISTENCE_NUMBER, A_MEAL, A_RESERVED_AT_NIGHT);

        Piece theRoyalRate = RoomPackage.ROYAL.getPiecesPerNight();
        assertEquals(new StayBreakdown(AN_EXISTENCE_NUMBER, SHARED_ROOM, A_MEAL.appetite(), theRoyalRate, List.of(),
                A_MEAL.appetite(), theRoyalRate, A_MEAL.portions()), breakdown);
    }

    @Test
    void givenBookedStayWithAmenities_whenBreakdown_thenAmenitiesApply() {
        Stay comfortStay = Stay.booked(
                new Reservation(A_RESERVED_AT_NIGHT, RoomPackage.COMFORT, A_STAY_DURATION, SHARED_ROOM),
                A_ROOM_NUMBER);
        comfortStay.subscribeAmenity(new SetMenuAmenity(), A_RESERVED_AT_NIGHT);
        comfortStay.subscribeAmenity(new HalfBoardAmenity(), A_RESERVED_AT_NIGHT);

        StayBreakdown breakdown = comfortStay.breakdown(AN_EXISTENCE_NUMBER, A_MEAL, A_RESERVED_AT_NIGHT);

        assertEquals(new StayBreakdown(AN_EXISTENCE_NUMBER, SHARED_ROOM, 3, RoomPackage.COMFORT.getPiecesPerNight(),
                List.of(AmenityType.SET_MENU, AmenityType.HALF_BOARD), 2, new Piece(BigDecimal.valueOf(152)),
                List.of(new Portion(FoodType.PLANT, 2))), breakdown);
    }

    @Test
    void givenActiveStay_whenBreakdown_thenTonightsAmenityApplies() {
        stay.activate();
        stay.subscribeAmenity(new SetMenuAmenity(), THE_FIRST_NIGHT);

        StayBreakdown breakdown = stay.breakdown(AN_EXISTENCE_NUMBER, A_MEAL, THE_FIRST_NIGHT);

        Meal theMealWithSetMenu = A_MEAL.withOneMorePortion();
        assertEquals(new StayBreakdown(AN_EXISTENCE_NUMBER, SHARED_ROOM, A_MEAL.appetite(),
                RoomPackage.ROYAL.getPiecesPerNight(), List.of(AmenityType.SET_MENU), theMealWithSetMenu.appetite(),
                new Piece(BigDecimal.valueOf(340)), theMealWithSetMenu.portions()), breakdown);
    }

    @Test
    void givenThreeChosenDiets_whenBillingNightAndBreakdown_thenBothUseTheSameRoundedFinalRate() {
        Stay comfortStay = Stay.booked(
                new Reservation(A_RESERVED_AT_NIGHT, RoomPackage.COMFORT, A_STAY_DURATION, SHARED_ROOM),
                A_ROOM_NUMBER);
        comfortStay.subscribeAmenity(new ChosenDietAmenity(new HerbivoreDiet()), A_RESERVED_AT_NIGHT);
        comfortStay.subscribeAmenity(new ChosenDietAmenity(new HerbivoreDiet()), A_RESERVED_AT_NIGHT);
        comfortStay.subscribeAmenity(new ChosenDietAmenity(new HerbivoreDiet()), A_RESERVED_AT_NIGHT);

        comfortStay.addNightlyFeeToBilledAmount(THE_FIRST_NIGHT);
        StayBreakdown breakdown = comfortStay.breakdown(AN_EXISTENCE_NUMBER, A_MEAL, A_RESERVED_AT_NIGHT);

        Piece theRoundedFinalRate = new Piece(new BigDecimal("292.97"));
        assertEquals(theRoundedFinalRate, comfortStay.getTotalBilledAmount());
        assertEquals(theRoundedFinalRate, breakdown.finalRate());
    }

    @Test
    void givenPrivateStay_whenBreakdown_thenBaseRateIsQuadrupled() {
        Stay privateStay = Stay.booked(A_PRIVATE_COMFORT_RESERVATION, A_ROOM_NUMBER);

        StayBreakdown breakdown = privateStay.breakdown(AN_EXISTENCE_NUMBER, A_MEAL, A_RESERVED_AT_NIGHT);

        assertEquals(new Piece(BigDecimal.valueOf(600)), breakdown.baseRate());
    }

    @Test
    void givenACopy_whenActivatingTheCopy_thenTheOriginalIsNotActive() {
        Stay copy = stay.copy();

        copy.activate();

        assertFalse(stay.isActive());
    }
}
