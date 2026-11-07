package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Cause;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RefusalReason;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TravellerTest {

    private static final ExistenceNumber AN_EXISTANCE_NUMBER = new ExistenceNumber("EX-4417-Q");
    private static final String A_NAME = "Aliqua";
    private static final Species A_SPECIES = Species.QUIDAM;
    private static final int A_MASS = 100;
    private static final HomeDimension A_HOME_DIMENSION = HomeDimension.SALARIA;
    private static final int A_NIGHT = 6;
    private static final int THE_NEXT_NIGHT = A_NIGHT + 1;
    private static final FoodType A_FOOD_TYPE = A_SPECIES.getSuitableFoodTypes().get(0);
    private static final int A_QUANTITY = 6;
    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final int A_RESERVATION_NIGHT = A_NIGHT - 1;
    private static final int A_STAY_DURATION = 3;
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final RefusalReason NO_REFUSAL_REASON = null;

    @Mock
    private Stay stay;
    @Mock
    private Pantry pantry;
    private Traveller traveller;
    private Servings servings;

    @BeforeEach
    void setUp() {
        traveller = new Traveller(AN_EXISTANCE_NUMBER, A_NAME, A_SPECIES, A_MASS, A_HOME_DIMENSION);
        servings = new Servings();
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
    void givenOneFoodType_whenCalculatingPortion_thenPortionIsMassDividedBy40RoundedUp() {
        int portion = traveller.calculerPortion(1);

        assertEquals(3, portion);
    }

    @Test
    void givenSeveralFoodTypes_whenCalculatingPortion_thenPortionIsSplitAndRoundedUp() {
        int portion = traveller.calculerPortion(2);

        assertEquals(2, portion);
    }

    @Test
    void givenTravellerNotInARoom_whenServing_thenPantryIsNotUsed() {
        traveller.serveTraveller(pantry, A_NIGHT, servings);

        verifyNoInteractions(pantry);
    }

    @Test
    void givenNotEnoughFood_whenServing_thenStayIsEndedEarly() {
        traveller.addStay(stay);
        when(stay.isActive()).thenReturn(true);
        when(stay.hasSpentNight(A_NIGHT)).thenReturn(true);
        when(stay.getLastNight()).thenReturn(A_NIGHT + 1);
        when(pantry.sendFoodToOccupant(any(), anyInt())).thenAnswer(invocation -> invocation.getArgument(1));
        when(pantry.sendFoodToOccupant(eq(A_FOOD_TYPE), anyInt())).thenReturn(0);

        traveller.serveTraveller(pantry, A_NIGHT, servings);

        verify(stay).endStayEarly(A_NIGHT);
    }

    @Test
    void givenEnoughFood_whenServing_thenMealIsRecordedAsSatisfied() {
        traveller.addStay(stay);
        when(stay.isActive()).thenReturn(true);
        when(stay.hasSpentNight(A_NIGHT)).thenReturn(true);
        when(pantry.sendFoodToOccupant(any(), anyInt())).thenAnswer(invocation -> invocation.getArgument(1));

        traveller.serveTraveller(pantry, A_NIGHT, servings);

        verify(stay).recordMeal(true);
    }

    @Test
    void givenNotEnoughFood_whenServing_thenMealIsRecordedAsUnsatisfied() {
        traveller.addStay(stay);
        when(stay.isActive()).thenReturn(true);
        when(stay.hasSpentNight(A_NIGHT)).thenReturn(true);
        when(stay.getLastNight()).thenReturn(A_NIGHT + 1);
        when(pantry.sendFoodToOccupant(any(), anyInt())).thenReturn(0);

        traveller.serveTraveller(pantry, A_NIGHT, servings);

        verify(stay).recordMeal(false);
    }

    @Test
    void givenStayAlreadyCompletingTonight_whenUnderfed_thenDepartureCauseStaysCompleted() {
        traveller.addStay(stay);
        traveller.resetDeparture();
        when(stay.isActive()).thenReturn(true);
        when(stay.hasSpentNight(A_NIGHT)).thenReturn(true);
        when(stay.getLastNight()).thenReturn(A_NIGHT);
        when(pantry.sendFoodToOccupant(any(), anyInt())).thenReturn(0);

        traveller.serveTraveller(pantry, A_NIGHT, servings);

        assertEquals(Cause.STAY_COMPLETED, traveller.getDeparture().cause());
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
        traveller.addStay(new Stay(Status.ACTIVE, A_RESERVATION_NIGHT, A_ROOM_PACKAGE, A_STAY_DURATION,
                A_ROOM_NUMBER, NO_REFUSAL_REASON));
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

    private void givenAStaySpentTonightEndingAt(int lastNight) {
        traveller.addStay(stay);
        when(stay.hasSpentNight(A_NIGHT)).thenReturn(true);
        when(stay.getLastNight()).thenReturn(lastNight);
    }
}
