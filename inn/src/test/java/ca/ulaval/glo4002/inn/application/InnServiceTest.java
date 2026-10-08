package ca.ulaval.glo4002.inn.application;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomCapacity;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomConfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomReconfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.PlacedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;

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
}
