package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.KitchenSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.rooms.Dormitory;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.staff.Staff;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.KitchenFirstStrategy;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyTypes;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingStrategy;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayBreakdown;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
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
    private static final Servings THE_TRAVELLERS_SERVINGS = new Servings();
    private static final boolean SHARED_ROOM = false;

    private Inn inn;
    private TravellerInfo aTravellerInfo;

    @Mock
    private Species species;
    @Mock
    private Pantry pantry;
    @Mock
    private Dormitory dormitory;
    @Mock
    private Rooms rooms;
    @Mock
    private Room room;
    @Mock
    private Travellers travellers;
    @Mock
    private Action anAction;
    @Mock
    private Action anotherAction;
    @Mock
    private Traveller knownTraveller;
    @Mock
    private Staff staff;
    @Mock
    private Amenity amenity;
    @Captor
    private ArgumentCaptor<Subscription> subscriptionCaptor;

    @BeforeEach
    void setUp() {
        when(dormitory.getRooms()).thenReturn(rooms);
        inn = new Inn(A_NIGHT, pantry, dormitory, travellers, staff, new FrontDesk(), NO_LAST_NIGHT_SUMMARY);
        aTravellerInfo = new TravellerInfo(new ExistenceNumber("EX-4417-Q"), "Aliqua", species, 100,
                HomeDimension.SALARIA);
    }

    @Test
    void givenNewInn_whenGetNight_thenNightNumber0() {
        Inn newInn = new Inn();

        assertEquals(FIRST_NIGHT, newInn.getCurrentNight());
    }

    @Test
    void whenCreated_thenRoomsAndPantryAreStaffedWorkplaces() {
        verify(staff).addWorkplace(rooms);
        verify(staff).addWorkplace(pantry);
    }

    @Test
    void whenExecuteNight_thenNightNumberIncrements() {
        Inn innFirstNight = new Inn(FIRST_NIGHT, pantry, dormitory, travellers, staff, new FrontDesk(),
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

        InOrder inOrder = inOrder(anAction, travellers);
        inOrder.verify(anAction).execute(inn);
        inOrder.verify(travellers)
                .checkinWaitingTravellers(eq(THE_NEXT_NIGHT), any(), any(FactLog.class));
    }

    @Test
    void whenExecuteNight_thenConsequencesAreProcessedInOrder() {
        when(dormitory.getRooms()).thenReturn(rooms);
        givenAnEstablishedShift();

        inn.executeNight(A_STAFFING_STRATEGY);

        InOrder inOrder = inOrder(travellers, staff, pantry);
        inOrder.verify(travellers)
                .checkinWaitingTravellers(eq(THE_NEXT_NIGHT), eq(rooms), any(FactLog.class));
        inOrder.verify(staff).establishShift(A_STAFFING_STRATEGY, travellers, THE_NEXT_NIGHT);
        inOrder.verify(pantry).stockDeliveries(THE_NEXT_NIGHT);
        inOrder.verify(pantry).discardExpired(THE_NEXT_NIGHT);
        inOrder.verify(travellers).serveOccupants(pantry, THE_NEXT_NIGHT);
        inOrder.verify(travellers).checkoutOccupants(eq(THE_NEXT_NIGHT), eq(rooms), any(FactLog.class));
        inOrder.verify(travellers).billOccupants(THE_NEXT_NIGHT);
    }

    @Test
    void whenExecuteNight_thenReservesAreSummarizedAfterTheConsequences() {
        givenAnEstablishedShift();

        inn.executeNight(A_STAFFING_STRATEGY);

        InOrder inOrder = inOrder(travellers, pantry);
        inOrder.verify(travellers).billOccupants(THE_NEXT_NIGHT);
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
        when(travellers.getServings()).thenReturn(THE_TRAVELLERS_SERVINGS);

        inn.executeNight(A_STAFFING_STRATEGY);

        assertSame(THE_TRAVELLERS_SERVINGS, inn.getLastNightSummary().servings());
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
        when(dormitory.getRooms()).thenReturn(rooms);
        givenAnEstablishedShift();

        inn.executeNight(A_STAFFING_STRATEGY);

        ArgumentCaptor<FactLog> recordedFactLog = ArgumentCaptor.forClass(FactLog.class);
        verify(travellers).checkoutOccupants(eq(THE_NEXT_NIGHT), eq(rooms), recordedFactLog.capture());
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
        when(travellers.findOrCreateTraveller(aTravellerInfo)).thenReturn(knownTraveller);

        inn.requestAStay(aTravellerInfo, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        verify(travellers).findOrCreateTraveller(aTravellerInfo);
    }

    @Test
    void whenRequestAStay_thenDormitoryBooksTheStayForTheRegisteredTraveller() {
        when(travellers.findOrCreateTraveller(aTravellerInfo)).thenReturn(knownTraveller);

        inn.requestAStay(aTravellerInfo, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        verify(dormitory).requestAStay(A_NIGHT, knownTraveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS, SHARED_ROOM);
    }

    @Test
    void whenConfigureRoom_thenDormitorySetsItUpAtCurrentNight() {
        inn.configureRoom(room);

        verify(dormitory).configureARoom(A_NIGHT, room);
    }

    @Test
    void whenReconfigureRoom_thenDormitoryReconfiguresItAtCurrentNight() {
        inn.reconfigureRoom(room);

        verify(dormitory).reconfigureARoom(A_NIGHT, room);
    }

    @Test
    void givenZeroNights_whenRequestAStay_thenNoTravellerIsRegistered() {
        inn.requestAStay(aTravellerInfo, A_ROOM_PACKAGE, ZERO_NIGHTS);

        verify(travellers, never()).findOrCreateTraveller(any());
    }

    @Test
    void givenNoRoomPackage_whenRequestAStay_thenNoTravellerIsRegistered() {
        inn.requestAStay(aTravellerInfo, NO_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        verify(travellers, never()).findOrCreateTraveller(any());
    }

    @Test
    void whenGetPresentTravellers_thenDelegateToTravellers() {
        inn.getPresentTravellers();

        verify(travellers).presentOrderByRoomPackage();
    }

    @Test
    void whenGetPresentTravellers_thenPresentTravellersAreReturned() {
        List<Traveller> presentTravellers = List.of(knownTraveller);
        when(travellers.presentOrderByRoomPackage()).thenReturn(presentTravellers);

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

        verify(travellers).subscribeAmenity(aTravellerInfo.existenceNumber(), amenity, A_NIGHT,
                inn.getRejectedAmenities());
    }

    @Test
    void givenNoAmenity_whenSubscribeAmenity_thenNothingIsSubscribed() {
        inn.subscribeAmenity(aTravellerInfo.existenceNumber(), null);

        verify(travellers, never()).subscribeAmenity(any(), any(), anyInt(), any());
    }

    @Test
    void whenBreakdownStay_thenTravellerBreaksDownAtCurrentNight() {
        ExistenceNumber anExistenceNumber = aTravellerInfo.existenceNumber();
        int anAppetite = 3;
        StayBreakdown theStayBreakdown = new StayBreakdown(anExistenceNumber, SHARED_ROOM, anAppetite,
                A_ROOM_PACKAGE.getPiecesPerNight(), List.of(), anAppetite, A_ROOM_PACKAGE.getPiecesPerNight(),
                List.of());
        when(travellers.findTraveller(anExistenceNumber)).thenReturn(knownTraveller);
        when(knownTraveller.breakdownStay(A_NIGHT)).thenReturn(theStayBreakdown);

        StayBreakdown breakdown = inn.breakdownStay(anExistenceNumber);

        assertSame(theStayBreakdown, breakdown);
    }

    private void givenAnEstablishedShift() {
        when(staff.getCurrentShift()).thenReturn(A_SHIFT_SUMMARY);
    }
}
