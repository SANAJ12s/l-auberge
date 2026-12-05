package ca.ulaval.glo4002.inn.domain;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.DeparturesSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.KitchenSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ServingsSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.rooms.Dormitory;
import ca.ulaval.glo4002.inn.domain.rooms.LodgingOffice;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.staff.StaffMembers;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.KitchenFirstStrategy;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyTypes;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingStrategy;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayBreakdown;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InnTest {

    private static final int FIRST_NIGHT = 0;
    private static final int A_NIGHT = 67;
    private static final int THE_NEXT_NIGHT = A_NIGHT + 1;
    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 7;
    private static final int A_DELIVERY_DELAY = 3;
    private static final String A_SUBSCRIPTION_NAME = "Boucherie";
    private static final int A_PERIOD = 4;
    private static final int AN_EXECUTION_NIGHT = 1;
    private static final ProcessedOrder A_PROCESSED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY,
            A_NIGHT, A_NIGHT + A_DELIVERY_DELAY);
    private static final List<ProcessedOrder> A_PROCESSED_ORDER_LIST = List.of(A_PROCESSED_ORDER, A_PROCESSED_ORDER);
    private static final Subscription A_SUBSCRIPTION = new Subscription(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY,
            A_PERIOD, AN_EXECUTION_NIGHT);
    private static final List<Subscription> A_SUBSCRIPTION_LIST = List.of(A_SUBSCRIPTION);
    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final RoomPackage NO_ROOM_PACKAGE = null;
    private static final LastNightSummary NO_LAST_NIGHT_SUMMARY = null;
    private static final int A_NUMBER_OF_NIGHTS = 3;
    private static final int ZERO_NIGHTS = 0;
    private static final StaffingStrategy A_STAFFING_STRATEGY = new KitchenFirstStrategy();
    private static final ShiftSummary A_SHIFT_SUMMARY = new ShiftSummary(StaffingPolicyTypes.KITCHEN_FIRST, null,
            List.of(),
            List.of(), List.of());
    private static final int A_DEMAND = 12;
    private static final String A_COOK = "Brann";
    private static final int A_COOKING_CAPACITY = 10;
    private static final String NO_FRESHNESS_KEEPER = null;
    private static final int A_STOCK_AT_SERVICE_TIME = 40;
    private static final List<KitchenSummary> SOME_RESERVES = List.of(new KitchenSummary(A_FOOD_TYPE, A_DEMAND,
            List.of(A_COOK), A_COOKING_CAPACITY, NO_FRESHNESS_KEEPER, A_STOCK_AT_SERVICE_TIME));
    private static final ServingsSummary THE_TRAVELLERS_SERVINGS_SUMMARY = new ServingsSummary();
    private static final boolean SHARED_ROOM = false;

    private Inn inn;
    private TravellerInfo aTravellerInfo;

    @Mock
    private Species species;
    @Mock
    private Pantry pantry;
    @Mock
    private LodgingOffice lodgingOffice;
    @Mock
    private Dormitory dormitory;
    @Mock
    private Room room;
    @Mock
    private TravellerRegistry travellerRegistry;
    @Mock
    private Action anAction;
    @Mock
    private Action anotherAction;
    @Mock
    private Traveller knownTraveller;
    @Mock
    private StaffMembers staffMembers;
    @Mock
    private Amenity amenity;
    @Captor
    private ArgumentCaptor<Subscription> subscriptionCaptor;

    @BeforeEach
    void setUp() {
        inn = new Inn(A_NIGHT, pantry, lodgingOffice, travellerRegistry, staffMembers, new FrontDesk(),
                NO_LAST_NIGHT_SUMMARY);
        aTravellerInfo = new TravellerInfo(new ExistenceNumber("EX-4417-Q"), "Aliqua", species, 100,
                HomeDimension.SALARIA);
    }

    @Test
    void givenNewInn_whenGetNight_thenNightNumber0() {
        Inn newInn = new Inn();

        assertEquals(FIRST_NIGHT, newInn.getCurrentNight());
    }

    @Test
    void givenNewInn_whenCheckingForAnExecutedNight_thenHasNone() {
        Inn newInn = new Inn();

        assertFalse(newInn.hasExecutedANight());
    }

    @Test
    void givenAnExecutedNight_whenCheckingForAnExecutedNight_thenHasOne() {
        assertTrue(inn.hasExecutedANight());
    }

    @Test
    void givenNoNightExecuted_whenGetLastNightSummary_thenThrowNoNightExecutedException() {
        Inn newInn = new Inn();

        assertThrows(NoNightExecutedException.class, newInn::getLastNightSummary);
    }

    @Test
    void whenExecuteNight_thenNightNumberIncrements() {
        Inn innFirstNight = new Inn(FIRST_NIGHT, pantry, lodgingOffice, travellerRegistry, staffMembers,
                new FrontDesk(),
                NO_LAST_NIGHT_SUMMARY);
        givenAnEstablishedShift();

        int night1 = innFirstNight.executeNight(A_STAFFING_STRATEGY);
        int night2 = innFirstNight.executeNight(A_STAFFING_STRATEGY);

        assertEquals(1, night1);
        assertEquals(2, night2);
    }

    @Test
    void whenActionIsAdded_thenActionIsNotExecutedBeforeNight() {
        inn.addFoodAction(anAction);

        verify(anAction, never()).execute(any());
    }

    @Test
    void givenPendingAction_whenExecuteNight_thenActionIsExecutedWithInnContext() {
        inn.addFoodAction(anAction);
        givenAnEstablishedShift();

        inn.executeNight(A_STAFFING_STRATEGY);

        verify(anAction).execute(inn);
    }

    @Test
    void givenPendingActions_whenExecuteNight_thenActionsAreExecutedInOrderOfArrival() {
        inn.addFoodAction(anAction);
        inn.addFoodAction(anotherAction);
        givenAnEstablishedShift();

        inn.executeNight(A_STAFFING_STRATEGY);

        InOrder inOrder = inOrder(anAction, anotherAction);
        inOrder.verify(anAction).execute(any());
        inOrder.verify(anotherAction).execute(any());
    }

    @Test
    void givenPendingAction_whenExecuteNightTwice_thenActionIsExecutedOnce() {
        inn.addFoodAction(anAction);
        givenAnEstablishedShift();

        inn.executeNight(A_STAFFING_STRATEGY);
        inn.executeNight(A_STAFFING_STRATEGY);

        verify(anAction, times(1)).execute(any());
    }

    @Test
    void givenPendingAction_whenExecuteNight_thenActionIsExecutedBeforeFirstConsequence() {
        inn.addFoodAction(anAction);
        givenAnEstablishedShift();

        inn.executeNight(A_STAFFING_STRATEGY);

        InOrder inOrder = inOrder(anAction, travellerRegistry);
        inOrder.verify(anAction).execute(inn);
        inOrder.verify(travellerRegistry)
                .checkinWaitingTravellers(eq(THE_NEXT_NIGHT), any(), any(FactLog.class));
    }

    @Test
    void whenExecuteNight_thenConsequencesAreProcessedInOrder() {
        when(lodgingOffice.getDormitory()).thenReturn(dormitory);
        givenAnEstablishedShift();

        inn.executeNight(A_STAFFING_STRATEGY);

        InOrder inOrder = inOrder(travellerRegistry, staffMembers, pantry);
        inOrder.verify(travellerRegistry)
                .checkinWaitingTravellers(eq(THE_NEXT_NIGHT), eq(dormitory), any(FactLog.class));
        inOrder.verify(staffMembers)
                .establishShift(A_STAFFING_STRATEGY, dormitory, pantry, travellerRegistry, THE_NEXT_NIGHT);
        inOrder.verify(pantry).stockDeliveries(THE_NEXT_NIGHT);
        inOrder.verify(pantry).discardExpired(THE_NEXT_NIGHT);
        inOrder.verify(travellerRegistry).presentInOrder();
        inOrder.verify(travellerRegistry).serveOccupants(pantry, THE_NEXT_NIGHT);
        inOrder.verify(travellerRegistry).checkoutOccupants(eq(THE_NEXT_NIGHT), eq(dormitory), any(FactLog.class));
        inOrder.verify(travellerRegistry).billOccupants(THE_NEXT_NIGHT);
    }

    @Test
    void whenExecuteNight_thenReservesAreSummarizedAfterTheConsequences() {
        givenAnEstablishedShift();

        inn.executeNight(A_STAFFING_STRATEGY);

        InOrder inOrder = inOrder(travellerRegistry, pantry);
        inOrder.verify(travellerRegistry).billOccupants(THE_NEXT_NIGHT);
        inOrder.verify(pantry).summarizeKitchens();
    }

    @Test
    void whenExecuteNight_thenLastNightSummaryIsTheOneOfTheExecutedNight() {
        givenAnEstablishedShift();

        inn.executeNight(A_STAFFING_STRATEGY);

        assertEquals(THE_NEXT_NIGHT, inn.getLastNightSummary().night());
    }

    @Test
    void whenExecuteNight_thenLastNightSummaryHoldsTheEstablishedShift() {
        givenAnEstablishedShift();

        inn.executeNight(A_STAFFING_STRATEGY);

        assertEquals(A_SHIFT_SUMMARY, inn.getLastNightSummary().shiftSummary());
    }

    @Test
    void whenExecuteNight_thenLastNightSummaryHoldsTheTravellersServings() {
        givenAnEstablishedShift();
        when(travellerRegistry.serveOccupants(pantry, THE_NEXT_NIGHT)).thenReturn(THE_TRAVELLERS_SERVINGS_SUMMARY);

        inn.executeNight(A_STAFFING_STRATEGY);

        assertSame(THE_TRAVELLERS_SERVINGS_SUMMARY, inn.getLastNightSummary().servingsSummary());
    }

    @Test
    void whenExecuteNight_thenLastNightSummaryHasPantryReserves() {
        givenAnEstablishedShift();
        when(pantry.summarizeKitchens()).thenReturn(SOME_RESERVES);

        inn.executeNight(A_STAFFING_STRATEGY);

        assertEquals(SOME_RESERVES, inn.getLastNightSummary().reserves());
    }

    @Test
    void whenExecuteNight_thenLastNightLogIsForTheExecutedNight() {
        givenAnEstablishedShift();

        inn.executeNight(A_STAFFING_STRATEGY);

        assertEquals(THE_NEXT_NIGHT, inn.getLastNightLog().night());
    }

    @Test
    void whenExecuteNight_thenLastNightLogHoldsFactsRecordedByTravellers() {
        when(lodgingOffice.getDormitory()).thenReturn(dormitory);
        givenAnEstablishedShift();

        inn.executeNight(A_STAFFING_STRATEGY);

        ArgumentCaptor<FactLog> recordedFactLog = ArgumentCaptor.forClass(FactLog.class);
        verify(travellerRegistry).checkoutOccupants(eq(THE_NEXT_NIGHT), eq(dormitory), recordedFactLog.capture());
        assertSame(recordedFactLog.getValue(), inn.getLastNightLog().factLog());
    }

    @Test
    void whenGetOrders_thenProcessedOrdersAreReturned() {
        when(pantry.getOrders()).thenReturn(A_PROCESSED_ORDER_LIST);

        List<ProcessedOrder> orders = inn.getOrders();

        assertEquals(A_PROCESSED_ORDER_LIST, orders);
    }

    @Test
    void whenGetSubscriptions_thenSubscriptionsAreReturned() {
        when(pantry.getSubscriptions()).thenReturn(A_SUBSCRIPTION_LIST);

        List<Subscription> subscriptions = inn.getSubscriptions();

        assertEquals(A_SUBSCRIPTION_LIST, subscriptions);
    }

    @Test
    void whenCancelSubscription_thenPantryCancelsSubscriptionByName() {
        inn.cancelSubscription(A_SUBSCRIPTION_NAME);

        verify(pantry).cancelSubscription(A_SUBSCRIPTION_NAME);
    }

    @Test
    void whenPlaceOrder_thenOrderIsAddedForDeliveryAfterTheDelay() {
        inn.placeOrder(A_FOOD_TYPE, A_QUANTITY, A_DELIVERY_DELAY);

        verify(pantry).addOrder(A_PROCESSED_ORDER);
    }

    @Test
    void whenSubscribe_thenFirstDeliveryIsOnePeriodAfterCurrentNight() {
        inn.subscribe(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD);

        verify(pantry).addSubscription(subscriptionCaptor.capture());
        assertEquals(A_NIGHT + A_PERIOD, subscriptionCaptor.getValue().getNextDeliveryNight());
    }

    @Test
    void whenRequestAStay_thenTravellerIsRegisteredFromTheTravellerInfo() {
        when(travellerRegistry.findOrCreateTraveller(aTravellerInfo)).thenReturn(knownTraveller);

        inn.requestAStay(aTravellerInfo, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        verify(travellerRegistry).findOrCreateTraveller(aTravellerInfo);
    }

    @Test
    void whenRequestAStay_thenDormitoryBooksTheStayForTheRegisteredTraveller() {
        when(travellerRegistry.findOrCreateTraveller(aTravellerInfo)).thenReturn(knownTraveller);

        inn.requestAStay(aTravellerInfo, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        verify(lodgingOffice).requestAStay(A_NIGHT, knownTraveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS, SHARED_ROOM);
    }

    @Test
    void whenConfigureRoom_thenDormitorySetsItUpAtCurrentNight() {
        inn.configureRoom(room);

        verify(lodgingOffice).configureARoom(A_NIGHT, room);
    }

    @Test
    void whenReconfigureRoom_thenDormitoryReconfiguresItAtCurrentNight() {
        inn.reconfigureRoom(room);

        verify(lodgingOffice).reconfigureARoom(A_NIGHT, room);
    }

    @Test
    void givenZeroNights_whenRequestAStay_thenNoTravellerIsRegistered() {
        inn.requestAStay(aTravellerInfo, A_ROOM_PACKAGE, ZERO_NIGHTS);

        verify(travellerRegistry, never()).findOrCreateTraveller(any());
    }

    @Test
    void givenNoRoomPackage_whenRequestAStay_thenNoTravellerIsRegistered() {
        inn.requestAStay(aTravellerInfo, NO_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        verify(travellerRegistry, never()).findOrCreateTraveller(any());
    }

    @Test
    void whenGetPresentTravellers_thenDelegateToTravellers() {
        inn.getPresentTravellers();

        verify(travellerRegistry).presentOrderByRoomPackage();
    }

    @Test
    void whenGetPresentTravellers_thenPresentTravellersAreReturned() {
        List<Traveller> presentTravellers = List.of(knownTraveller);
        when(travellerRegistry.presentOrderByRoomPackage()).thenReturn(presentTravellers);

        List<Traveller> returnedTravellers = inn.getPresentTravellers();

        assertEquals(presentTravellers, returnedTravellers);
    }

    @Test
    void givenAmenityAction_whenExecuteNight_thenActionIsExecuted() {
        inn.addAmenityAction(anAction);
        givenAnEstablishedShift();

        inn.executeNight(A_STAFFING_STRATEGY);

        verify(anAction).execute(inn);
    }

    @Test
    void whenSubscribeAmenity_thenTravellersSubscribeItAtTheCurrentNight() {
        inn.subscribeAmenity(aTravellerInfo.existenceNumber(), amenity);

        verify(travellerRegistry).subscribeAmenity(aTravellerInfo.existenceNumber(), amenity, A_NIGHT,
                inn.getRejectedAmenities());
    }

    @Test
    void givenNoAmenity_whenSubscribeAmenity_thenNothingIsSubscribed() {
        inn.subscribeAmenity(aTravellerInfo.existenceNumber(), null);

        verify(travellerRegistry, never()).subscribeAmenity(any(), any(), anyInt(), any());
    }

    @Test
    void givenNoSpecies_whenHireEmployee_thenNobodyIsHired() {
        inn.hireEmployee("Mimic", null);

        verify(staffMembers, never()).hire(any(), any());
    }

    @Test
    void whenBreakdownStay_thenTravellerBreaksDownAtCurrentNight() {
        ExistenceNumber anExistenceNumber = aTravellerInfo.existenceNumber();
        int anAppetite = 3;
        StayBreakdown theStayBreakdown = new StayBreakdown(anExistenceNumber, SHARED_ROOM, anAppetite,
                A_ROOM_PACKAGE.getPiecesPerNight(), List.of(), anAppetite, A_ROOM_PACKAGE.getPiecesPerNight(),
                List.of());
        when(travellerRegistry.findTraveller(anExistenceNumber)).thenReturn(knownTraveller);
        when(knownTraveller.breakdownStay(A_NIGHT)).thenReturn(theStayBreakdown);

        StayBreakdown breakdown = inn.breakdownStay(anExistenceNumber);

        assertSame(theStayBreakdown, breakdown);
    }

    @Test
    void givenAPresentMetamorph_whenFindPresentMetamorphs_thenItsMetamorphIsFound() {
        Metamorph metamorph = new Metamorph();
        Traveller metamorphTraveller = new Traveller(new ExistenceNumber("EX-300"), "Fac", metamorph, 70,
                HomeDimension.NIMBE);
        when(travellerRegistry.presentOrderByRoomPackage()).thenReturn(List.of(metamorphTraveller));

        Map<Traveller, Metamorph> metamorphs = inn.findPresentMetamorphs();

        assertSame(metamorph, metamorphs.get(metamorphTraveller));
    }

    @Test
    void givenAPresentTravellerWhoIsNotAMetamorph_whenFindPresentMetamorphs_thenNoMetamorphIsFound() {
        when(travellerRegistry.presentOrderByRoomPackage()).thenReturn(List.of(knownTraveller));

        Map<Traveller, Metamorph> metamorphs = inn.findPresentMetamorphs();

        assertTrue(metamorphs.isEmpty());
    }

    @Test
    void givenACopy_whenAddingAnActionToTheCopy_thenTheOriginalHasNoPendingAction() {
        Inn copy = inn.copy();

        copy.addFoodAction(anAction);

        assertTrue(inn.getFrontDesk().getFoodActions().isEmpty());
    }

    private void givenAnEstablishedShift() {
        when(staffMembers.establishShift(any(), any(), any(), any(), anyInt())).thenReturn(A_SHIFT_SUMMARY);
    }
}
