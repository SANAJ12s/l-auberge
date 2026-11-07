package ca.ulaval.glo4002.inn.application;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.*;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.nightLog.ConsulateGateway;
import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.nightLog.NightLog;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.*;
import ca.ulaval.glo4002.inn.domain.staff.StaffingPolicy;
import ca.ulaval.glo4002.inn.domain.travellers.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InnServiceTest {

    private static final int A_NIGHT = 67;
    private static final int A_NUMBER = 67;
    private static final int A_NON_ZERO_NIGHT = 67;
    private static final int A_ZERO_NIGHT = 0;

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 7;
    private static final int A_ORDERED_AT_NIGHT = 34000;
    private static final int A_DELIVERY_NIGHT = 67;
    private static final String A_SUBSCRIPTION_NAME = "Boucherie";
    private static final int A_PERIOD = 4;
    private static final int AN_EXECUTION_NIGHT = 1;

    private static final ProcessedOrder A_PROCESSED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY,
            A_ORDERED_AT_NIGHT, A_DELIVERY_NIGHT);
    private static final List<ProcessedOrder> A_PROCESSED_ORDER_LIST = List.of(A_PROCESSED_ORDER, A_PROCESSED_ORDER);
    private static final Subscription A_SUBSCRIPTION = new Subscription(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY,
            A_PERIOD, AN_EXECUTION_NIGHT);
    private static final List<Subscription> A_SUBSCRIPTION_LIST = List.of(A_SUBSCRIPTION);

    private static final Pantry A_PANTRY = new Pantry();
    private static final Rooms ROOMS = new Rooms();

    private static final String AN_EXISTANCE_STRING_NUMBER = "EX-4417-Q";
    private static final ExistenceNumber AN_EXISTANCE_NUMBER = new ExistenceNumber(AN_EXISTANCE_STRING_NUMBER);
    private static final String A_TRAVELLER_NAME = "Aliqua";
    private static final Species A_SPECIES = Species.MERFOLK;
    private static final int A_MASS = A_NUMBER;
    private static final HomeDimension A_HOME_DIMENSION = HomeDimension.BOUCANIA;
    private static final Traveller A_TRAVELLER = new Traveller(AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME, A_SPECIES, A_MASS,
            A_HOME_DIMENSION);
    private static final List<Traveller> A_TRAVELLER_LIST = List.of(A_TRAVELLER);

    private static final Departures ANY_DEPARTURES = new Departures();
    private static final Servings ANY_SERVINGS = new Servings();
    private static final LastNightSummary A_SUMMARY = new LastNightSummary(A_NIGHT, ANY_SERVINGS, ANY_DEPARTURES, null,
            List.of());
    private static final StaffingPolicy A_POLICY = StaffingPolicy.KITCHEN_FIRST;
    private static final NightLog A_NIGHT_LOG = new NightLog(A_NIGHT, new FactLog());

    @Mock
    private InnRepository repository;
    @Mock
    private ConsulateGateway consulateGateway;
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
        service.executeNight(A_POLICY);

        verify(inn).executeNight(A_POLICY);
    }

    @Test
    void whenExecuteNight_thenReturnsCurrentNight() {
        when(inn.executeNight(A_POLICY)).thenReturn(A_NIGHT);

        int currentNight = service.executeNight(A_POLICY);

        assertEquals(A_NIGHT, currentNight);
    }

    @Test
    void whenExecuteNight_thenSavesInn() {
        service.executeNight(A_POLICY);

        verify(repository).save(inn);
    }

    @Test
    void whenExecuteNight_thenTransmitsLastNightLogThroughGateway() {
        when(inn.getLastNightLog()).thenReturn(A_NIGHT_LOG);

        service.executeNight(A_POLICY);

        verify(consulateGateway).transmitNightLog(A_NIGHT_LOG);
    }

    @Test
    void whenExecuteNight_thenTransmitsNightLogAfterNightIsExecuted() {
        service.executeNight(A_POLICY);

        InOrder inOrder = inOrder(inn, consulateGateway);
        inOrder.verify(inn).executeNight(A_POLICY);
        inOrder.verify(consulateGateway).transmitNightLog(any());
    }

    @Test
    void whenGetInnState_thenReturnsCurrentNight() {
        when(inn.getCurrentNight()).thenReturn(A_NIGHT);

        int innState = service.getInnState();

        assertEquals(A_NIGHT, innState);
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
    void whenGetSubscriptions_thenDelegateToInn() {
        service.getSubscriptions();

        verify(inn).getSubscriptions();
    }

    @Test
    void whenGetSubscriptions_thenReturnsSubscriptionList() {
        when(inn.getSubscriptions()).thenReturn(A_SUBSCRIPTION_LIST);

        List<Subscription> subscriptions = service.getSubscriptions();

        assertEquals(A_SUBSCRIPTION_LIST, subscriptions);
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
    void whenGetTraveller_thenDelegateToInn() {
        when(inn.getTraveller(AN_EXISTANCE_NUMBER)).thenReturn(A_TRAVELLER);

        service.getTraveller(AN_EXISTANCE_STRING_NUMBER);

        verify(inn).getTraveller(AN_EXISTANCE_NUMBER);
    }

    @Test
    void whenGetTraveller_thenReturnTraveller() {
        when(inn.getTraveller(AN_EXISTANCE_NUMBER)).thenReturn(A_TRAVELLER);

        Traveller traveller = service.getTraveller(AN_EXISTANCE_STRING_NUMBER);

        assertEquals(A_TRAVELLER, traveller);
    }

    @Test
    void whenGetPresentTravellers_thenDelegateToInn() {
        service.getPresentTravellers();

        verify(inn).getPresentTravellers();
    }

    @Test
    void whenGetPresentTravellers_thenReturnsPresentTravellers() {
        when(inn.getPresentTravellers()).thenReturn(A_TRAVELLER_LIST);

        List<Traveller> presentTravellers = service.getPresentTravellers();

        assertEquals(A_TRAVELLER_LIST, presentTravellers);
    }

    @Test
    void givenCurrentNightNotZero_whenGetLastNight_thenDelegateToInn() {
        when(inn.getCurrentNight()).thenReturn(A_NON_ZERO_NIGHT);

        service.getLastNight();

        verify(inn).getCurrentNight();
    }

    @Test
    void givenCurrentNightNotZero_whenGetLastNight_thenReturnsLastNightSummary() {
        when(inn.getCurrentNight()).thenReturn(A_NON_ZERO_NIGHT);
        when(inn.getLastNightSummary()).thenReturn(A_SUMMARY);

        LastNightSummary summary = service.getLastNight();

        assertEquals(A_SUMMARY, summary);
    }

    @Test
    void givenCurrentNightZero_whenGetLastNight_thenThrowNoNightExecutedException() {
        when(inn.getCurrentNight()).thenReturn(A_ZERO_NIGHT);

        assertThrows(NoNightExecutedException.class, () -> service.getLastNight());
    }

}
