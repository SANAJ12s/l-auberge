package ca.ulaval.glo4002.inn.application;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.PlacedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomCapacity;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomConfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomReconfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.settings.*;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.actions.StayConfiguration;
import ca.ulaval.glo4002.inn.domain.travellers.actions.TravellerConfiguration;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayDuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InnServiceTest {

    private static final int A_NUMBER = 67;
    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 7;
    private static final int A_DELIVERY_DELAY = 3;
    private static final int A_ORDERED_AT_NIGHT = 34000;
    private static final int A_DELIVERY_NIGHT = 67;
    private static final PlacedOrder A_PLACED_ORDER = new PlacedOrder(A_FOOD_TYPE, A_QUANTITY, A_DELIVERY_DELAY);
    private static final ProcessedOrder A_PROCESSED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY,
            A_ORDERED_AT_NIGHT, A_DELIVERY_NIGHT);
    private static final List<ProcessedOrder> A_PROCESSED_ORDER_LIST = List.of(A_PROCESSED_ORDER, A_PROCESSED_ORDER);
    private static final Pantry A_PANTRY = new Pantry();
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(A_NUMBER);
    private static final Atmosphere AN_ATMOSPHERE = Atmosphere.HUMID;
    private static final Gravity A_GRAVITY = Gravity.HEAVY;
    private static final Temperature A_TEMPERATURE = Temperature.COLD;
    private static final Ambiance AN_AMBIANCE = new Ambiance(AN_ATMOSPHERE, A_GRAVITY, A_TEMPERATURE);
    private static final RoomCapacity A_ROOM_CAPACITY = new RoomCapacity(A_NUMBER);
    private static final Room A_ROOM = new Room(A_ROOM_NUMBER, AN_AMBIANCE, A_ROOM_CAPACITY);
    private static final RoomConfiguration A_ROOM_COMFIGURATION = new RoomConfiguration(A_ROOM);
    private static final RoomReconfiguration A_ROOM_RECOMFIGURATION = new RoomReconfiguration(A_ROOM);
    private static final Rooms ROOMS = new Rooms();
    private static final String AN_EXISTANCE_STRING_NUMBER = "EX-4417-Q";
    private static final ExistanceNumber AN_EXISTANCE_NUMBER = new ExistanceNumber("EX-4417-Q");
    private static final TravellerName A_TRAVELLER_NAME = new TravellerName("Aliqua");
    private static final Species A_SPECIES = Species.ONDIN;
    private static final TravellerMassKg A_MASS = new TravellerMassKg(A_NUMBER);
    private static final HomeDimension A_HOME_DIMENSION = HomeDimension.BOUCANIA;
    private static final Traveller A_TRAVELLER = new Traveller(AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME, A_SPECIES, A_MASS,
            A_HOME_DIMENSION);
    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final StayDuration A_NUMBER_OF_NIGHTS = new StayDuration(A_NUMBER);
    private static final Stay A_STAY = new Stay(A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
    private static final TravellerConfiguration A_TRAVELLER_CONFIGURATION = new TravellerConfiguration(A_TRAVELLER,
            A_STAY);
    private static final StayConfiguration A_STAY_CONFIGURATION = new StayConfiguration(A_TRAVELLER, A_STAY);
    private static final Travellers TRAVELLERS = new Travellers();

    @Mock
    private InnRepository repository;
    @Mock
    private Inn inn;
    @InjectMocks
    private InnService service;

    @BeforeEach
    void setUp() {
        when(repository.getInn()).thenReturn(inn);
    }

    @Test
    void whenExecuteNight_thenDelegatesToInn() {
        service.executeNight();

        verify(inn).executeNight();
    }

    @Test
    void whenExecuteNight_thenReturnsCurrentNight() {
        when(inn.executeNight()).thenReturn(A_NUMBER);

        int currentNight = service.executeNight();

        assertEquals(A_NUMBER, currentNight);
    }

    @Test
    void whenExecuteNight_thenSavesInn() {
        service.executeNight();

        verify(repository).save(inn);
    }

    @Test
    void whenGetInnState_thenReturnsCurrentNight() {
        when(inn.getCurrentNight()).thenReturn(A_NUMBER);

        int innState = service.getInnState();

        assertEquals(A_NUMBER, innState);
    }

    @Test
    void whenOrderPlaced_thenDelegateToInn() {
        service.processOrder(A_PLACED_ORDER);

        verify(inn).processOrder(A_PLACED_ORDER);
    }

    @Test
    void whenOrderPlaced_thenSavesInn() {
        service.processOrder(A_PLACED_ORDER);

        verify(repository).save(inn);
    }

    @Test
    void whenGetOrders_thenDelegateToInn() {
        service.getOrders();

        verify(inn).getOrders();
    }

    @Test
    void whenGetOrders_thenReturnsProcessedOrderList() {
        when(inn.getOrders()).thenReturn(A_PROCESSED_ORDER_LIST);
        List<ProcessedOrder> orders = service.getOrders();

        assertEquals(A_PROCESSED_ORDER_LIST, orders);
    }

    @Test
    void whengetPantry_thenDelegateToInn() {
        service.getPantry();

        verify(inn).getPantry();
    }

    @Test
    void whengetPantry_thenReturnPantry() {
        when(inn.getPantry()).thenReturn(A_PANTRY);

        Pantry pantry = service.getPantry();

        assertEquals(A_PANTRY, pantry);
    }

    @Test
    void whenAddRoom_thenDelegateToInn() {
        service.addRoom(A_ROOM_COMFIGURATION);

        verify(inn).addRoom(A_ROOM_COMFIGURATION);
    }

    @Test
    void whenReconfigureRoom_thenDelegateToInn() {
        service.reconfigureRoom(A_ROOM_RECOMFIGURATION);

        verify(inn).reconfigureRoom(A_ROOM_RECOMFIGURATION);
    }

    @Test
    void whengetRooms_thenDelegateToInn() {
        service.getRooms();

        verify(inn).getRooms();
    }

    @Test
    void whengetRooms_thenReturnRooms() {
        when(inn.getRooms()).thenReturn(ROOMS);

        Rooms rooms = service.getRooms();

        assertEquals(ROOMS, rooms);
    }

    @Test
    void whenAddTraveller_thenDelegateToInn() {
        service.addTraveller(A_TRAVELLER_CONFIGURATION);

        verify(inn).addTraveller(A_TRAVELLER_CONFIGURATION);
    }

    @Test
    void whenConfigureStay_thenDelegateToInn() {
        service.configureStay(A_STAY_CONFIGURATION);

        verify(inn).configureStay(A_STAY_CONFIGURATION);
    }

    @Test
    void whenGetTraveller_thenDelegateToInn() {
        service.getTraveller(AN_EXISTANCE_STRING_NUMBER);

        verify(inn).getTraveller(AN_EXISTANCE_NUMBER);
    }

    @Test
    void whenGetTraveller_thenReturnTraveller() {
        service.getTraveller(AN_EXISTANCE_STRING_NUMBER);
        when(inn.getTraveller(AN_EXISTANCE_NUMBER)).thenReturn(A_TRAVELLER);

        Traveller traveller = service.getTraveller(AN_EXISTANCE_STRING_NUMBER);

        assertEquals(A_TRAVELLER, traveller);
    }
}
