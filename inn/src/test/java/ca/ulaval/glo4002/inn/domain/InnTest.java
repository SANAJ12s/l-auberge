package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomCapacity;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomConfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomReconfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.*;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.actions.DemandStayAction;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RefusalReason;
import ca.ulaval.glo4002.inn.domain.travellers.stays.ReservedAtNight;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayDuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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
    private static final int A_NUMBER = 67;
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
    private static final int A_NEXT_NUMBER = A_NUMBER + 1;
    private static final Rooms ANY_ROOMS = new Rooms();
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(A_NUMBER);
    private static final Atmosphere AN_ATMOSPHERE = Atmosphere.HUMID;
    private static final Gravity A_GRAVITY = Gravity.HEAVY;
    private static final Temperature A_TEMPERATURE = Temperature.COLD;
    private static final Ambiance AN_AMBIANCE = new Ambiance(AN_ATMOSPHERE, A_GRAVITY, A_TEMPERATURE);
    private static final RoomCapacity A_ROOM_CAPACITY = new RoomCapacity(A_NUMBER);
    private static final Room A_ROOM = new Room(A_ROOM_NUMBER, AN_AMBIANCE, A_ROOM_CAPACITY);
    private static final RoomConfiguration A_ROOM_COMFIGURATION = new RoomConfiguration(A_ROOM);
    private static final RoomReconfiguration A_ROOM_RECOMFIGURATION = new RoomReconfiguration(A_ROOM);
    private static final RejectedRooms ANY_REJECTED_ROOMS = new RejectedRooms();
    private static final Travellers ANY_TRAVELLERS = new Travellers();
    private static final ExistanceNumber AN_EXISTANCE_NUMBER = new ExistanceNumber("EX-4417-Q");
    private static final TravellerName A_TRAVELLER_NAME = new TravellerName("Aliqua");
    private static final Species A_SPECIES = Species.ONDIN;
    private static final TravellerMassKg A_MASS = new TravellerMassKg(A_NUMBER);
    private static final HomeDimension A_HOME_DIMENSION = HomeDimension.BOUCANIA;
    private static final Traveller A_TRAVELLER = new Traveller(AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME, A_SPECIES, A_MASS,
            A_HOME_DIMENSION);
    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final int A_NUMBER_OF_NIGHTS = 3;
    private static final DemandStayAction A_DEMAND_STAY_ACTION = new DemandStayAction(A_TRAVELLER, A_ROOM_PACKAGE,
            A_NUMBER_OF_NIGHTS);
    private static final StayDuration ONE_NIGHT = new StayDuration(1);
    private static final StayDuration MANY_NIGHTS = new StayDuration(A_NUMBER);
    private static final ReservedAtNight RESERVED_BEFORE_EXECUTED_NIGHT = new ReservedAtNight(A_NUMBER);
    private static final ReservedAtNight RESERVED_ON_EXECUTED_NIGHT = new ReservedAtNight(A_NEXT_NUMBER);
    private static final RefusalReason NO_REFUSAL_REASON = null;
    private static final Occupant THE_TRAVELLER_AS_OCCUPANT = new Occupant(AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME);
    private static final float NOTHING_BILLED = 0;

    @Mock
    private Pantry pantry;
    @Mock
    private Action anAction;
    @Mock
    private Action anotherAction;
    @Mock
    private List<Action> pendingActions;
    private Inn inn;

    @BeforeEach
    void setUp() {
        inn = new Inn(A_NIGHT, pantry, ANY_ROOMS, ANY_REJECTED_ROOMS, ANY_TRAVELLERS);
    }

    @Test
    void givenNewInn_whenGetNight_thenNightNumber0() {
        Inn newInn = new Inn();

        assertEquals(FIRST_NIGHT, newInn.getCurrentNight());
    }

    @Test
    void whenExecuteNight_thenNightNumberIncrements() {
        Inn innFirstNight = new Inn(FIRST_NIGHT, pantry, ANY_ROOMS, ANY_REJECTED_ROOMS, ANY_TRAVELLERS);

        int night1 = innFirstNight.executeNight();
        int night2 = innFirstNight.executeNight();

        assertEquals(1, night1);
        assertEquals(2, night2);
    }

    @Test
    void whenActionIsAdded_thenActionIsNotExecutedBeforeNight() {
        inn.addAction(anAction);

        verify(anAction, never()).execute(any());
    }

    @Test
    void givenPendingAction_whenExecuteNight_thenActionIsExecutedWithInnContext() {
        inn.addAction(anAction);

        inn.executeNight();

        verify(anAction)
                .execute(new ActionContext(THE_NEXT_NIGHT, pantry, ANY_ROOMS, ANY_REJECTED_ROOMS, ANY_TRAVELLERS));
    }

    @Test
    void givenPendingActions_whenExecuteNight_thenActionsAreExecutedInOrderOfArrival() {
        inn.addAction(anAction);
        inn.addAction(anotherAction);

        inn.executeNight();

        InOrder inOrder = inOrder(anAction, anotherAction);
        inOrder.verify(anAction).execute(any());
        inOrder.verify(anotherAction).execute(any());
    }

    @Test
    void givenPendingAction_whenExecuteNightTwice_thenActionIsExecutedOnce() {
        inn.addAction(anAction);

        inn.executeNight();
        inn.executeNight();

        verify(anAction, times(1)).execute(any());
    }

    @Test
    void givenPendingAction_whenExecuteNight_thenActionIsExecutedBeforeConsequences() {
        inn.addAction(anAction);

        inn.executeNight();

        InOrder inOrder = inOrder(anAction, pantry);
        inOrder.verify(anAction).execute(any());
        inOrder.verify(pantry).stockDeliveries(THE_NEXT_NIGHT);
    }

    @Test
    void whenExecuteNight_thenStocksDeliveriesBeforeDiscardingExpired() {
        inn.executeNight();

        InOrder inOrder = inOrder(pantry);
        inOrder.verify(pantry).stockDeliveries(THE_NEXT_NIGHT);
        inOrder.verify(pantry).discardExpired(THE_NEXT_NIGHT);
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
    void whenAddRoom_thenDelegateToPendingAction() {
        Inn newInn = new Inn(A_NUMBER, pantry, ANY_ROOMS, ANY_REJECTED_ROOMS, ANY_TRAVELLERS, pendingActions);
        newInn.addRoom(A_ROOM_COMFIGURATION);

        verify(pendingActions).add(A_ROOM_COMFIGURATION);
    }

    @Test
    void whenReconfigureRoom_thenDelegateToPendingAction() {
        Inn newInn = new Inn(A_NUMBER, pantry, ANY_ROOMS, ANY_REJECTED_ROOMS, ANY_TRAVELLERS, pendingActions);
        newInn.reconfigureRoom(A_ROOM_RECOMFIGURATION);

        verify(pendingActions).add(A_ROOM_RECOMFIGURATION);
    }

    @Test
    void whenConfigureStay_thenDelegateToPendingAction() {
        Inn newInn = new Inn(A_NUMBER, pantry, ANY_ROOMS, ANY_REJECTED_ROOMS, ANY_TRAVELLERS, pendingActions);
        newInn.configureStay(A_DEMAND_STAY_ACTION);

        verify(pendingActions).add(A_DEMAND_STAY_ACTION);
    }

    @Test
    void givenBookedStay_whenExecuteNight_thenStayIsActive() {
        Stay stay = aBookedStay(RESERVED_BEFORE_EXECUTED_NIGHT, MANY_NIGHTS);
        Inn innWithAGuest = innHosting(stay);

        innWithAGuest.executeNight();

        assertEquals(Status.ACTIVE, stay.getStatus());
    }

    @Test
    void givenBookedStayStarting_whenExecuteNight_thenTheNightIsBilled() {
        Stay stay = aBookedStay(RESERVED_BEFORE_EXECUTED_NIGHT, MANY_NIGHTS);
        Inn innWithAGuest = innHosting(stay);

        innWithAGuest.executeNight();

        assertEquals(A_ROOM_PACKAGE.getPiecesPerNight().getAmount(), stay.getTotalBilledAmount().getAmount());
    }

    @Test
    void givenBookedStayStarting_whenExecuteNight_thenStayIsActive() {
        Stay stay = aBookedStay(RESERVED_BEFORE_EXECUTED_NIGHT, MANY_NIGHTS);
        Inn innWithAGuest = innHosting(stay);

        innWithAGuest.executeNight();

        assertEquals(Status.ACTIVE, stay.getStatus());
    }

    @Test
    void givenOneNightStayStarting_whenExecuteNightTwice_thenStayIsEnded() {
        Stay stay = aBookedStay(RESERVED_BEFORE_EXECUTED_NIGHT, ONE_NIGHT);
        Inn innWithAGuest = innHosting(stay);

        innWithAGuest.executeNight();
        innWithAGuest.executeNight();

        assertEquals(Status.ENDED, stay.getStatus());
    }

    @Test
    void givenBooked_whenExecuteNight_thenTravellerIsInTheRoom() {
        Stay stay = aBookedStay(RESERVED_BEFORE_EXECUTED_NIGHT, MANY_NIGHTS);
        Inn innWithAGuest = innHosting(stay);

        innWithAGuest.executeNight();

        Occupant expectedOccupant = new Occupant(AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME);
        assertEquals(expectedOccupant, innWithAGuest.getRooms().get(A_ROOM_NUMBER).getOccupants().getFirst());
    }

    @Test
    void givenOneNightStayStarting_whenExecuteNightTwice_thenItsPlaceIsReleased() {
        Stay stay = aBookedStay(RESERVED_BEFORE_EXECUTED_NIGHT, ONE_NIGHT);
        Inn innWithAGuest = innHosting(stay);

        innWithAGuest.executeNight();
        innWithAGuest.executeNight();

        assertTrue(innWithAGuest.getRooms().get(A_ROOM_NUMBER).isEmpty());
    }

    @Test
    void givenOneNightStayStartingOnExecutedNight_whenExecuteNight_thenTheNightIsBilledOnce() {
        Stay stay = aBookedStay(RESERVED_BEFORE_EXECUTED_NIGHT, ONE_NIGHT);
        Inn innWithAGuest = innHosting(stay);

        innWithAGuest.executeNight();

        float expectedAmount = A_ROOM_PACKAGE.getPiecesPerNight().getAmount();
        assertEquals(expectedAmount, stay.getTotalBilledAmount().getAmount());
    }

    private Stay aBookedStay(ReservedAtNight reservedAtNight, StayDuration duration) {
        return new Stay(Status.BOOKED, reservedAtNight, A_ROOM_PACKAGE, duration, A_ROOM_NUMBER, NO_REFUSAL_REASON);
    }

    private Inn innHosting(Stay stay) {
        Room room = new Room(A_ROOM_NUMBER, AN_AMBIANCE, A_ROOM_CAPACITY);
        room.addOccupant(THE_TRAVELLER_AS_OCCUPANT);
        Rooms rooms = new Rooms();
        rooms.configure(room);
        Traveller traveller = new Traveller(AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME, A_SPECIES, A_MASS, A_HOME_DIMENSION);
        traveller.addStay(stay);
        Travellers travellers = new Travellers();
        travellers.createTraveller(traveller);
        return new Inn(A_NUMBER, pantry, rooms, ANY_REJECTED_ROOMS, travellers);
    }
}
