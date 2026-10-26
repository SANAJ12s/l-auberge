package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummarySnapshotter;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.nightLog.Facts;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionStatus;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerMassKg;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerName;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RefusalReason;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.interfaces.rest.LastNightSummary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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
    private static final Rooms ANY_ROOMS = new Rooms();
    private static final RejectedRooms ANY_REJECTED_ROOMS = new RejectedRooms();
    private static final Departures ANY_DEPARTURES = new Departures();
    private static final Servings ANY_SERVINGS = new Servings();
    private static final LastNightSummary A_SUMMARY = new LastNightSummary(FIRST_NIGHT, ANY_SERVINGS, ANY_DEPARTURES);
    private static final int A_NEGATIVE_QUANTITY = -3;
    private static final int A_NEGATIVE_DELIVERY_DELAY = -1;
    private static final int A_NEGATIVE_PERIOD = -1;
    private static final int A_ZERO_PERIOD = 0;
    private static final ExistanceNumber AN_EXISTANCE_NUMBER = new ExistanceNumber("EX-4417-Q");
    private static final TravellerName A_TRAVELLER_NAME = new TravellerName("Aliqua");
    private static final Species A_SPECIES = Species.QUIDAM;
    private static final Traveller A_TRAVELLER = new Traveller(AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME, A_SPECIES,
            new TravellerMassKg(100), HomeDimension.SALARIA);
    private static final Occupant THE_TRAVELLER_AS_OCCUPANT = new Occupant(AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME);
    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final int A_NUMBER_OF_NIGHTS = 3;
    private static final int ZERO_NIGHTS = 0;
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(7);

    private Inn inn;

    @Mock
    private Pantry pantry;
    @Mock
    private Rooms rooms;
    @Mock
    private RejectedRooms rejectedRooms;
    @Mock
    private Travellers travellers;
    @Mock
    private Room room;
    @Mock
    private Traveller knownTraveller;
    @Mock
    private Action anAction;
    @Mock
    private Action anotherAction;
    @Mock
    private LastNightSummarySnapshotter snapshoter;
    @Captor
    private ArgumentCaptor<Subscription> subscriptionCaptor;
    @Captor
    private ArgumentCaptor<Stay> stayCaptor;

    @BeforeEach
    void setUp() {
        inn = new Inn(A_NIGHT, pantry, rooms, rejectedRooms, travellers, snapshoter);
    }

    @Test
    void givenNewInn_whenGetNight_thenNightNumber0() {
        Inn newInn = new Inn();

        assertEquals(FIRST_NIGHT, newInn.getCurrentNight());
    }

    @Test
    void whenExecuteNight_thenNightNumberIncrements() {
        Inn innFirstNight = new Inn(FIRST_NIGHT, pantry, rooms, rejectedRooms, travellers, snapshoter);

        int night1 = innFirstNight.executeNight();
        int night2 = innFirstNight.executeNight();

        assertEquals(1, night1);
        assertEquals(2, night2);
    }

    @Test
    void whenActionIsAdded_thenActionIsNotExecutedBeforeNight() {
        inn.addPendingAction(anAction);

        verify(anAction, never()).execute(any());
    }

    @Test
    void givenPendingAction_whenExecuteNight_thenActionIsExecutedWithInnContext() {
        inn.addPendingAction(anAction);

        inn.executeNight();

        verify(anAction).execute(inn);
    }

    @Test
    void givenPendingActions_whenExecuteNight_thenActionsAreExecutedInOrderOfArrival() {
        inn.addPendingAction(anAction);
        inn.addPendingAction(anotherAction);

        inn.executeNight();

        InOrder inOrder = inOrder(anAction, anotherAction);
        inOrder.verify(anAction).execute(any());
        inOrder.verify(anotherAction).execute(any());
    }

    @Test
    void givenPendingAction_whenExecuteNightTwice_thenActionIsExecutedOnce() {
        inn.addPendingAction(anAction);

        inn.executeNight();
        inn.executeNight();

        verify(anAction, times(1)).execute(any());
    }

    @Test
    void givenPendingAction_whenExecuteNight_thenActionIsExecutedBeforeFirstConsequence() {
        inn.addPendingAction(anAction);

        inn.executeNight();

        InOrder inOrder = inOrder(anAction, travellers);
        inOrder.verify(anAction).execute(any());
        inOrder.verify(travellers).welcomeWaitingTravellers(eq(THE_NEXT_NIGHT), eq(ANY_DEPARTURES), any(Facts.class));
    }

    @Test
    void whenExecuteNight_thenConsequencesAreProcessedInOrder() {
        inn.executeNight();

        InOrder inOrder = inOrder(travellers, pantry);
        inOrder.verify(travellers).welcomeWaitingTravellers(eq(THE_NEXT_NIGHT), eq(ANY_DEPARTURES), any(Facts.class));
        inOrder.verify(pantry).stockDeliveries(THE_NEXT_NIGHT);
        inOrder.verify(pantry).discardExpired(THE_NEXT_NIGHT);
        inOrder.verify(travellers).serveOccupants(pantry, THE_NEXT_NIGHT);
        inOrder.verify(travellers)
                .checkoutOccupants(eq(THE_NEXT_NIGHT), eq(ANY_ROOMS), eq(ANY_DEPARTURES), any(Facts.class));
        inOrder.verify(travellers).billOccupants(THE_NEXT_NIGHT);
    }

    @Test
    void whenExecuteNight_thenLastNightLogIsForTheExecutedNight() {
        inn.executeNight();

        assertEquals(THE_NEXT_NIGHT, inn.getLastNightLog().night());
    }

    @Test
    void whenExecuteNight_thenLastNightLogHoldsFactsRecordedByTravellers() {
        inn.executeNight();

        ArgumentCaptor<Facts> recordedFacts = ArgumentCaptor.forClass(Facts.class);
        verify(travellers).checkoutOccupants(eq(THE_NEXT_NIGHT), eq(ANY_ROOMS), eq(ANY_DEPARTURES),
                recordedFacts.capture());
        assertSame(recordedFacts.getValue(), inn.getLastNightLog().facts());
    }

    @Test
    void whenGetOrders_thenDelegateToPantry() {
        inn.getOrders();

        verify(pantry).getOrders();
    }

    @Test
    void whenGetOrders_thenProcessedOrdersAreReturned() {
        when(pantry.getOrders()).thenReturn(A_PROCESSED_ORDER_LIST);

        List<ProcessedOrder> orders = inn.getOrders();

        assertEquals(A_PROCESSED_ORDER_LIST, orders);
    }

    @Test
    void whenGetSubscriptions_thenDelegateToPantry() {
        inn.getSubscriptions();

        verify(pantry).getSubscriptions();
    }

    @Test
    void whenGetSubscriptions_thenSubscriptionsAreReturned() {
        when(pantry.getSubscriptions()).thenReturn(A_SUBSCRIPTION_LIST);

        List<Subscription> subscriptions = inn.getSubscriptions();

        assertEquals(A_SUBSCRIPTION_LIST, subscriptions);
    }

    @Test
    void whenSnapshotLastNightSummary_thenDeligateToLastNightSummarySnapshoter() {
        inn.snapshotLastNightSummary();

        verify(snapshoter).snapshotLastNightSummary(A_NIGHT);
    }

    @Test
    void whenSnapshotLastNightSummary_thenReturnNightSummarySnapshot() {
        when(snapshoter.snapshotLastNightSummary(A_NIGHT)).thenReturn(A_SUMMARY);

        LastNightSummary summary = inn.snapshotLastNightSummary();

        assertEquals(A_SUMMARY, summary);
    }

    @Test
    void whenCancelSubscription_thenPantryCancelsSubscriptionByName() {
        inn.cancelSubscription(A_SUBSCRIPTION_NAME);

        verify(pantry).cancelSubscription(A_SUBSCRIPTION_NAME);
    }

    @Test
    void givenValidSubscription_whenSubscribe_thenAddedSubscriptionIsActive() {
        inn.subscribe(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD);

        assertEquals(SubscriptionStatus.ACTIVE, addedSubscription().getStatus());
    }

    @Test
    void givenValidSubscription_whenSubscribe_thenAddedSubscriptionCarriesTheDetails() {
        inn.subscribe(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD);

        Subscription subscription = addedSubscription();
        assertEquals(A_SUBSCRIPTION_NAME, subscription.getName());
        assertEquals(A_FOOD_TYPE, subscription.getFoodType());
        assertEquals(A_QUANTITY, subscription.getQuantity());
        assertEquals(A_PERIOD, subscription.getPeriod());
    }

    @Test
    void givenValidSubscription_whenSubscribe_thenFirstDeliveryIsOnePeriodAfterCurrentNight() {
        inn.subscribe(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD);

        assertEquals(A_NIGHT + A_PERIOD, addedSubscription().getNextDeliveryNight());
    }

    @Test
    void givenNameAlreadyUsed_whenSubscribe_thenAddedSubscriptionIsRefused() {
        when(pantry.hasActiveSubscription(A_SUBSCRIPTION_NAME)).thenReturn(true);

        inn.subscribe(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD);

        assertEquals(SubscriptionStatus.REFUSED, addedSubscription().getStatus());
    }

    @Test
    void givenNameAlreadyUsed_whenSubscribe_thenRefusalReasonIsNameAlreadyUsed() {
        when(pantry.hasActiveSubscription(A_SUBSCRIPTION_NAME)).thenReturn(true);

        inn.subscribe(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD);

        assertEquals(Subscription.NAME_ALREADY_USED, addedSubscription().getRefusalReason());
    }

    @Test
    void givenInvalidFoodType_whenSubscribe_thenNoSubscriptionIsAdded() {
        inn.subscribe(A_SUBSCRIPTION_NAME, FoodType.INVALID, A_QUANTITY, A_PERIOD);

        verify(pantry, never()).addSubscription(any());
    }

    @Test
    void givenNegativeQuantity_whenSubscribe_thenNoSubscriptionIsAdded() {
        inn.subscribe(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_NEGATIVE_QUANTITY, A_PERIOD);

        verify(pantry, never()).addSubscription(any());
    }

    @Test
    void givenNegativePeriod_whenSubscribe_thenNoSubscriptionIsAdded() {
        inn.subscribe(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_NEGATIVE_PERIOD);

        verify(pantry, never()).addSubscription(any());
    }

    @Test
    void givenZeroPeriod_whenSubscribe_thenNoSubscriptionIsAdded() {
        inn.subscribe(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_ZERO_PERIOD);

        verify(pantry, never()).addSubscription(any());
    }

    @Test
    void givenValidOrder_whenPlaceOrder_thenOrderIsAddedToPantryAtCurrentNight() {
        inn.placeOrder(A_FOOD_TYPE, A_QUANTITY, A_DELIVERY_DELAY);

        verify(pantry).addOrder(A_PROCESSED_ORDER);
    }

    @Test
    void givenInvalidFoodType_whenPlaceOrder_thenOrderIsIgnored() {
        inn.placeOrder(FoodType.INVALID, A_QUANTITY, A_DELIVERY_DELAY);

        verify(pantry, never()).addOrder(any());
    }

    @Test
    void givenNegativeQuantity_whenPlaceOrder_thenOrderIsIgnored() {
        inn.placeOrder(A_FOOD_TYPE, A_NEGATIVE_QUANTITY, A_DELIVERY_DELAY);

        verify(pantry, never()).addOrder(any());
    }

    @Test
    void givenNegativeDeliveryDelay_whenPlaceOrder_thenOrderIsIgnored() {
        inn.placeOrder(A_FOOD_TYPE, A_QUANTITY, A_NEGATIVE_DELIVERY_DELAY);

        verify(pantry, never()).addOrder(any());
    }

    @Test
    void givenInvalidRoom_whenConfigureRoom_thenNothingHappens() {
        when(room.isValidRoom()).thenReturn(false);

        inn.configureRoom(room);

        verifyNoInteractions(rooms, rejectedRooms);
    }

    @Test
    void givenValidNonRejectableRoom_whenConfigureRoom_thenRoomIsConfigured() {
        when(room.isValidRoom()).thenReturn(true);

        inn.configureRoom(room);

        verify(rooms).configure(room);
    }

    @Test
    void givenValidNonRejectableRoom_whenConfigureRoom_thenRoomIsNotRejected() {
        when(room.isValidRoom()).thenReturn(true);

        inn.configureRoom(room);

        verifyNoInteractions(rejectedRooms);
    }

    @Test
    void givenRejectableRoom_whenConfigureRoom_thenRoomIsRejectedWithReason() {
        givenConfigRejectableRoom();

        inn.configureRoom(room);

        verify(rejectedRooms).reject(room, A_NIGHT, Operation.SETUP, Reason.ROOM_NUMBER_ALREADY_USED);
    }

    @Test
    void givenRejectableRoom_whenConfigureRoom_thenRoomIsNotConfigured() {
        givenConfigRejectableRoom();

        inn.configureRoom(room);

        verify(rooms, never()).configure(room);
    }

    @Test
    void givenInvalidRoom_whenReconfigureRoom_thenNothingHappens() {
        when(room.isValidRoom()).thenReturn(false);

        inn.reconfigureRoom(room);

        verifyNoInteractions(rooms, rejectedRooms);
    }

    @Test
    void givenValidNonRejectableRoom_whenReconfigureRoom_thenRoomIsReconfigured() {
        when(room.isValidRoom()).thenReturn(true);

        inn.reconfigureRoom(room);

        verify(rooms).reconfigure(room);
    }

    @Test
    void givenValidNonRejectableRoom_whenReconfigureRoom_thenRoomIsNotRejected() {
        when(room.isValidRoom()).thenReturn(true);

        inn.reconfigureRoom(room);

        verifyNoInteractions(rejectedRooms);
    }

    @Test
    void givenRoomNotEmpty_whenReconfigureRoom_thenRoomIsRejectedWithReason() {
        givenReconfigRejectableRoom(Reason.ROOM_NOT_EMPTY);

        inn.reconfigureRoom(room);

        verify(rejectedRooms).reject(room, A_NIGHT, Operation.RECONFIGURE, Reason.ROOM_NOT_EMPTY);
    }

    @Test
    void givenRejectableRoom_whenReconfigureRoom_thenRoomIsNotReconfigured() {
        givenReconfigRejectableRoom(Reason.ROOM_NOT_EMPTY);

        inn.reconfigureRoom(room);

        verify(rooms, never()).reconfigure(any());
    }

    @Test
    void givenNonExistingRoom_whenReconfigureRoom_thenRejectedWithRoomNotFound() {
        givenReconfigRejectableRoom(Reason.ROOM_NOT_FOUND);

        inn.reconfigureRoom(room);

        verify(rejectedRooms).reject(room, A_NIGHT, Operation.RECONFIGURE, Reason.ROOM_NOT_FOUND);
    }

    @Test
    void whenDemandStay_thenStayIsAddedToTheTraveller() {
        when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller);

        inn.demandStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        verify(knownTraveller).addStay(any());
    }

    @Test
    void whenDemandStay_thenStayIsReservedAtCurrentNight() {
        when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller);

        inn.demandStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        assertEquals(A_NIGHT, addedStay().getReservedAtNight().night());
    }

    @Test
    void givenZeroNights_whenDemandStay_thenTravellerIsNotRegistered() {
        inn.demandStay(A_TRAVELLER, A_ROOM_PACKAGE, ZERO_NIGHTS);

        verify(travellers, never()).findOrCreateTraveller(any());
    }

    @Test
    void givenNullRoomPackage_whenDemandStay_thenTravellerIsNotRegistered() {
        inn.demandStay(A_TRAVELLER, null, A_NUMBER_OF_NIGHTS);

        verify(travellers, never()).findOrCreateTraveller(any());
    }

    @Test
    void givenSuitableRoom_whenDemandStay_thenStayIsBookedInThatRoom() {
        givenSuitableRoomForKnownTraveller();
        when(room.getRoomNumber()).thenReturn(A_ROOM_NUMBER);

        inn.demandStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        Stay stay = addedStay();
        assertEquals(Status.BOOKED, stay.getStatus());
        assertEquals(A_ROOM_NUMBER, stay.getRoomNumber());
    }

    @Test
    void givenSuitableRoom_whenDemandStay_thenPlaceIsRetainedForTheTraveller() {
        givenSuitableRoomForKnownTraveller();
        when(room.getRoomNumber()).thenReturn(A_ROOM_NUMBER);

        inn.demandStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        verify(room).addOccupant(THE_TRAVELLER_AS_OCCUPANT);
    }

    @Test
    void givenNoSuitableRoom_whenDemandStay_thenStayIsRefusedForNoCompatibleRoom() {
        when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller);

        inn.demandStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        Stay stay = addedStay();
        assertEquals(Status.REFUSED, stay.getStatus());
        assertEquals(RefusalReason.NO_COMPATIBLE_ROOM, stay.getRefusalReason());
    }

    @Test
    void givenTravellerIsAlreadyStaying_whenDemandStay_thenStayIsRefusedForAlreadyStaying() {
        givenSuitableRoomForKnownTraveller();
        when(knownTraveller.hasAlreadyBookedAStay()).thenReturn(true);

        inn.demandStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        Stay stay = addedStay();
        assertEquals(Status.REFUSED, stay.getStatus());
        assertEquals(RefusalReason.ALREADY_STAYING, stay.getRefusalReason());
    }

    @Test
    void givenTravellerIsAlreadyStaying_whenDemandStay_thenNoPlaceIsRetained() {
        givenSuitableRoomForKnownTraveller();
        when(knownTraveller.hasAlreadyBookedAStay()).thenReturn(true);

        inn.demandStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        verify(room, never()).addOccupant(any());
    }

    private Subscription addedSubscription() {
        verify(pantry).addSubscription(subscriptionCaptor.capture());
        return subscriptionCaptor.getValue();
    }

    private Stay addedStay() {
        verify(knownTraveller).addStay(stayCaptor.capture());
        return stayCaptor.getValue();
    }

    private void givenConfigRejectableRoom() {
        when(room.isValidRoom()).thenReturn(true);
        when(rooms.configIsRejectable(room)).thenReturn(true);
    }

    private void givenReconfigRejectableRoom(Reason reason) {
        when(room.isValidRoom()).thenReturn(true);
        when(rooms.reconfigIsRejectable(room)).thenReturn(true);
        when(rooms.rejectionReason(room)).thenReturn(reason);
    }

    private void givenSuitableRoomForKnownTraveller() {
        when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller);
        when(rooms.findSuitableRoom(A_SPECIES)).thenReturn(room);
    }
}
