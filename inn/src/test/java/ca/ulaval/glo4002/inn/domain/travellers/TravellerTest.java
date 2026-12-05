package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Cause;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Serving;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ServingsSummary;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ServedMeal;
import ca.ulaval.glo4002.inn.domain.pantry.ServedPortion;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.diet.CarnivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Reservation;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayBreakdown;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.AmenityRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.ActiveState;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TravellerTest {

    private static final ExistenceNumber AN_EXISTANCE_NUMBER = new ExistenceNumber("EX-4417-Q");
    private static final String A_NAME = "Aliqua";
    private static final int A_MASS = 100;
    private static final int THE_APPETITE_FOR_THAT_MASS = 3;
    private static final HomeDimension A_HOME_DIMENSION = HomeDimension.SALARIA;
    private static final int A_NIGHT = 6;
    private static final int THE_NEXT_NIGHT = A_NIGHT + 1;
    private static final FoodType A_FOOD_TYPE_IN_THE_MEAL = FoodType.MEAT;
    private static final Meal THE_MEAL = new Meal(THE_APPETITE_FOR_THAT_MASS, new CarnivoreDiet());
    private static final int THE_APPETITE_AFTER_AMENITIES = THE_APPETITE_FOR_THAT_MASS + 1;
    private static final Meal THE_MEAL_AFTER_AMENITIES = new Meal(THE_APPETITE_AFTER_AMENITIES, new CarnivoreDiet());
    private static final ServedMeal A_SATISFIED_MEAL = new ServedMeal(List.of(new ServedPortion(
            A_FOOD_TYPE_IN_THE_MEAL, THE_APPETITE_FOR_THAT_MASS, THE_APPETITE_FOR_THAT_MASS)));
    private static final ServedMeal AN_UNSATISFIED_MEAL = new ServedMeal(List.of(new ServedPortion(
            A_FOOD_TYPE_IN_THE_MEAL, THE_APPETITE_FOR_THAT_MASS, 0)));
    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final int A_RESERVATION_NIGHT = A_NIGHT - 1;
    private static final int A_STAY_DURATION = 3;
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final AmenityType AN_AMENITY_TYPE = AmenityType.HALF_BOARD;
    private static final boolean SHARED_ROOM = false;

    @Mock
    private Species species;
    @Mock
    private Stay stay;
    @Mock
    private Pantry pantry;
    @Mock
    private Amenity amenity;
    private Traveller traveller;
    private ServingsSummary servingsSummary;

    @BeforeEach
    void setUp() {
        traveller = new Traveller(AN_EXISTANCE_NUMBER, A_NAME, species, A_MASS, A_HOME_DIMENSION);
        servingsSummary = new ServingsSummary();
    }

    @Test
    void whenAddStay_thenStayIsKept() {
        traveller.addStay(stay);

        assertEquals(List.of(stay), traveller.getStayHistory().getAll());
    }

    @Test
    void givenBookedOrActiveStay_whenCheckingIfAlreadyStaying_thenReturnsTrue() {
        traveller.addStay(stay);
        when(stay.isActiveOrBooked()).thenReturn(true);

        assertTrue(traveller.hasAlreadyBookedAStay());
    }

    @Test
    void givenBookedStay_whenGettingCurrentRoomPackage_thenBookedStayPackageIsReturned() {
        traveller.addStay(stay);
        when(stay.isActiveOrBooked()).thenReturn(true);
        when(stay.getRoomPackage()).thenReturn(A_ROOM_PACKAGE);

        assertEquals(A_ROOM_PACKAGE, traveller.getCurrentRoomPackage());
    }

    @Test
    void givenStayStartingTonight_whenFindingStayStartingTonight_thenThatStayIsFound() {
        traveller.addStay(stay);
        when(stay.startsAt(A_NIGHT)).thenReturn(true);

        assertSame(stay, traveller.findStayStartingAt(A_NIGHT));
    }

    @Test
    void givenNoStayStartingTonight_whenFindingStayStartingTonight_thenNothingIsFound() {
        traveller.addStay(stay);

        assertNull(traveller.findStayStartingAt(A_NIGHT));
    }

    @Test
    void givenStayEndingTonight_whenFindingStayEndingTonight_thenThatStayIsFound() {
        traveller.addStay(stay);
        when(stay.endsAt(A_NIGHT)).thenReturn(true);

        assertSame(stay, traveller.findStayEndingAt(A_NIGHT));
    }

    @Test
    void givenStaySpentTonight_whenFindingStaySpentTonight_thenThatStayIsFound() {
        traveller.addStay(stay);
        when(stay.hasSpentNight(A_NIGHT)).thenReturn(true);

        assertSame(stay, traveller.findStaySpentAt(A_NIGHT));
    }

    @Test
    void whenGetSpeciesType_thenTheTypeOfItsSpecies() {
        when(species.type()).thenReturn(SpeciesType.MENHIR);

        SpeciesType speciesType = traveller.getSpeciesType();

        assertEquals(SpeciesType.MENHIR, speciesType);
    }

    @Test
    void whenDemandFor_thenItsMealCountsOnePortionPerStarted40Kg() {
        givenAStayWhoseAmenitiesTurnTheMealInto(THE_MEAL);

        int demand = traveller.demandFor(A_FOOD_TYPE_IN_THE_MEAL, A_NIGHT);

        assertEquals(THE_APPETITE_FOR_THAT_MASS, demand);
    }

    @Test
    void givenAFoodTypeItsMealDoesNotContain_whenDemandFor_thenNothing() {
        givenAStayWhoseAmenitiesTurnTheMealInto(THE_MEAL);

        int demand = traveller.demandFor(FoodType.MINERAL, A_NIGHT);

        assertEquals(0, demand);
    }

    @Test
    void givenAmenitiesOnItsStay_whenDemandFor_thenDemandOfTheMealAfterAmenities() {
        givenAStayWhoseAmenitiesTurnTheMealInto(THE_MEAL_AFTER_AMENITIES);

        int demand = traveller.demandFor(A_FOOD_TYPE_IN_THE_MEAL, A_NIGHT);

        assertEquals(THE_APPETITE_AFTER_AMENITIES, demand);
    }

    @Test
    void givenTravellerNotInARoom_whenServing_thenPantryIsNotUsed() {
        traveller.serveTraveller(pantry, A_NIGHT, servingsSummary);

        verifyNoInteractions(pantry);
    }

    @Test
    void givenNotEnoughFood_whenServing_thenStayIsEndedEarly() {
        givenAnOccupantServed(AN_UNSATISFIED_MEAL);
        when(stay.isLastNight(A_NIGHT)).thenReturn(false);

        traveller.serveTraveller(pantry, A_NIGHT, servingsSummary);

        verify(stay).endStayEarly(A_NIGHT);
    }

    @Test
    void givenEnoughFood_whenServing_thenMealIsRecordedAsSatisfied() {
        givenAnOccupantServed(A_SATISFIED_MEAL);

        traveller.serveTraveller(pantry, A_NIGHT, servingsSummary);

        verify(stay).recordMeal(true);
    }

    @Test
    void givenNotEnoughFood_whenServing_thenMealIsRecordedAsUnsatisfied() {
        givenAnOccupantServed(AN_UNSATISFIED_MEAL);
        when(stay.isLastNight(A_NIGHT)).thenReturn(false);

        traveller.serveTraveller(pantry, A_NIGHT, servingsSummary);

        verify(stay).recordMeal(false);
    }

    @Test
    void givenStayAlreadyCompletingTonight_whenUnderfed_thenDepartureCauseStaysCompleted() {
        givenAnOccupantServed(AN_UNSATISFIED_MEAL);
        when(stay.isLastNight(A_NIGHT)).thenReturn(true);
        traveller.resetDeparture();

        traveller.serveTraveller(pantry, A_NIGHT, servingsSummary);

        assertEquals(Cause.STAY_COMPLETED, traveller.getDeparture().cause());
    }

    @Test
    void whenServing_thenPantryServesThePortionsOfItsMeal() {
        givenAnOccupantServed(A_SATISFIED_MEAL);

        traveller.serveTraveller(pantry, A_NIGHT, servingsSummary);

        verify(pantry).serveMeal(THE_MEAL.portions());
    }

    @Test
    void givenAmenitiesOnItsStay_whenServing_thenPantryServesTheMealAfterAmenities() {
        givenAStayWhoseAmenitiesTurnTheMealInto(THE_MEAL_AFTER_AMENITIES);
        when(stay.isActive()).thenReturn(true);
        when(pantry.serveMeal(THE_MEAL_AFTER_AMENITIES.portions())).thenReturn(A_SATISFIED_MEAL);

        traveller.serveTraveller(pantry, A_NIGHT, servingsSummary);

        verify(pantry).serveMeal(THE_MEAL_AFTER_AMENITIES.portions());
    }

    @Test
    void whenServing_thenTheServedMealIsRecordedInTheServings() {
        givenAnOccupantServed(A_SATISFIED_MEAL);

        traveller.serveTraveller(pantry, A_NIGHT, servingsSummary);

        assertEquals(List.of(new Serving(AN_EXISTANCE_NUMBER, A_FOOD_TYPE_IN_THE_MEAL, THE_APPETITE_FOR_THAT_MASS,
                THE_APPETITE_FOR_THAT_MASS)), servingsSummary.getAllServings());
    }

    @Test
    void givenStaySpentTonight_whenFinishingStayEarly_thenStayIsEnded() {
        givenAStaySpentTonightEndingAt(THE_NEXT_NIGHT);

        traveller.finishStayEarly(A_NIGHT);

        verify(stay).endStayEarly(A_NIGHT);
    }

    @Test
    void givenNoStaySpentTonight_whenFinishingStayEarly_thenNothingIsEnded() {
        traveller.addStay(stay);

        traveller.finishStayEarly(A_NIGHT);

        verify(stay, never()).endStayEarly(anyInt());
    }

    @Test
    void givenStayNotEndingTonight_whenLeaveDisgusted_thenCauseIsDisgusted() {
        givenAStaySpentTonightEndingAt(THE_NEXT_NIGHT);

        traveller.leaveDisgusted(A_NIGHT);

        assertEquals(Cause.DISGUSTED, traveller.getDeparture().cause());
    }

    @Test
    void givenStayNotEndingTonight_whenLeaveDisgusted_thenStayEndsTonight() {
        givenAStaySpentTonightEndingAt(THE_NEXT_NIGHT);

        traveller.leaveDisgusted(A_NIGHT);

        verify(stay).endStayEarly(A_NIGHT);
    }

    @Test
    void givenStayEndingTonight_whenLeaveDisgusted_thenCauseStaysCompleted() {
        givenAStaySpentTonightEndingAt(A_NIGHT);

        traveller.leaveDisgusted(A_NIGHT);

        assertEquals(Cause.STAY_COMPLETED, traveller.getDeparture().cause());
    }

    @Test
    void givenUnderfedTraveller_whenLeaveDisgusted_thenCauseStaysUnderfed() {
        Reservation reservation = new Reservation(A_RESERVATION_NIGHT, A_ROOM_PACKAGE, A_STAY_DURATION, false);
        traveller.addStay(new Stay(reservation, new ActiveState(reservation.period()), A_ROOM_NUMBER));
        traveller.finishStayEarly(A_NIGHT);

        traveller.leaveDisgusted(A_NIGHT);

        assertEquals(Cause.UNDERFED, traveller.getDeparture().cause());
    }

    @Test
    void givenNoStaySpentTonight_whenLeaveDisgusted_thenNothingIsEnded() {
        traveller.addStay(stay);

        traveller.leaveDisgusted(A_NIGHT);

        verify(stay, never()).endStayEarly(anyInt());
    }

    @Test
    void givenACurrentStay_whenSubscribeAmenity_thenStaySubscribesIt() {
        traveller.addStay(stay);
        when(stay.isActiveOrBooked()).thenReturn(true);

        traveller.subscribeAmenity(amenity, A_NIGHT, new RejectedAmenities());

        verify(stay).subscribeAmenity(amenity, A_NIGHT);
    }

    @Test
    void givenNoCurrentStay_whenSubscribeAmenity_thenSubscriptionIsRejectedAsStayNotOngoing() {
        traveller.addStay(stay);
        when(amenity.type()).thenReturn(AN_AMENITY_TYPE);
        RejectedAmenities rejectedAmenities = new RejectedAmenities();

        traveller.subscribeAmenity(amenity, A_NIGHT, rejectedAmenities);

        assertEquals(List.of(new RejectedAmenity(AN_EXISTANCE_NUMBER, AN_AMENITY_TYPE, A_NIGHT,
                AmenityRefusal.STAY_NOT_ONGOING)), rejectedAmenities.getAll());
    }

    @Test
    void givenCurrentStay_whenBreakdownStay_thenStayBreaksDownBaseMeal() {
        StayBreakdown theStayBreakdown = new StayBreakdown(AN_EXISTANCE_NUMBER, SHARED_ROOM,
                THE_APPETITE_FOR_THAT_MASS, A_ROOM_PACKAGE.getPiecesPerNight(), List.of(), THE_APPETITE_FOR_THAT_MASS,
                A_ROOM_PACKAGE.getPiecesPerNight(), THE_MEAL.portions());
        traveller.addStay(stay);
        when(stay.isActiveOrBooked()).thenReturn(true);
        when(species.mealFor(THE_APPETITE_FOR_THAT_MASS)).thenReturn(THE_MEAL);
        when(stay.breakdown(AN_EXISTANCE_NUMBER, THE_MEAL, A_NIGHT)).thenReturn(theStayBreakdown);

        StayBreakdown breakdown = traveller.breakdownStay(A_NIGHT);

        assertSame(theStayBreakdown, breakdown);
    }

    @Test
    void givenNoBookedOrActiveStay_whenBreakdownStay_thenTheLatestStayBreaksDownBaseMeal() {
        StayBreakdown theStayBreakdown = new StayBreakdown(AN_EXISTANCE_NUMBER, SHARED_ROOM,
                THE_APPETITE_FOR_THAT_MASS, A_ROOM_PACKAGE.getPiecesPerNight(), List.of(), THE_APPETITE_FOR_THAT_MASS,
                A_ROOM_PACKAGE.getPiecesPerNight(), THE_MEAL.portions());
        traveller.addStay(stay);
        when(species.mealFor(THE_APPETITE_FOR_THAT_MASS)).thenReturn(THE_MEAL);
        when(stay.breakdown(AN_EXISTANCE_NUMBER, THE_MEAL, A_NIGHT)).thenReturn(theStayBreakdown);

        StayBreakdown breakdown = traveller.breakdownStay(A_NIGHT);

        assertSame(theStayBreakdown, breakdown);
    }

    @Test
    void givenACopy_whenAddingAStayToTheCopy_thenTheOriginalHasNoStay() {
        Traveller copy = traveller.copy();

        copy.addStay(stay);

        assertTrue(traveller.getStayHistory().getAll().isEmpty());
    }

    private void givenAnOccupantServed(ServedMeal servedMeal) {
        givenAStayWhoseAmenitiesTurnTheMealInto(THE_MEAL);
        when(stay.isActive()).thenReturn(true);
        when(pantry.serveMeal(THE_MEAL.portions())).thenReturn(servedMeal);
    }

    private void givenAStayWhoseAmenitiesTurnTheMealInto(Meal mealAfterAmenities) {
        traveller.addStay(stay);
        when(stay.hasSpentNight(A_NIGHT)).thenReturn(true);
        when(species.mealFor(THE_APPETITE_FOR_THAT_MASS)).thenReturn(THE_MEAL);
        when(stay.applyAmenities(A_NIGHT, THE_MEAL)).thenReturn(mealAfterAmenities);
    }

    private void givenAStaySpentTonightEndingAt(int lastNight) {
        traveller.addStay(stay);
        when(stay.hasSpentNight(A_NIGHT)).thenReturn(true);
        when(stay.isLastNight(A_NIGHT)).thenReturn(lastNight == A_NIGHT);
    }
}
