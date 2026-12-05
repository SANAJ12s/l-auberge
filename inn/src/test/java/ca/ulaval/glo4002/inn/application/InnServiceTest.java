package ca.ulaval.glo4002.inn.application;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.*;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.DeparturesSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ServingsSummary;
import ca.ulaval.glo4002.inn.domain.nightLog.ConsulateGateway;
import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.nightLog.NightLog;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.rooms.Dormitory;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyFactory;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyTypes;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingStrategy;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayBreakdown;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;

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
    private static final Dormitory DORMITORY = new Dormitory();
    private static final RejectedAmenities REJECTED_AMENITIES = new RejectedAmenities();

    private static final String AN_EXISTANCE_STRING_NUMBER = "EX-4417-Q";
    private static final ExistenceNumber AN_EXISTANCE_NUMBER = new ExistenceNumber(AN_EXISTANCE_STRING_NUMBER);
    private static final String A_TRAVELLER_NAME = "Aliqua";
    private static final int A_MASS = A_NUMBER;
    private static final HomeDimension A_HOME_DIMENSION = HomeDimension.BOUCANIA;
    private static final boolean SHARED_ROOM = false;

    private static final DeparturesSummary ANY_DEPARTURES_SUMMARY = new DeparturesSummary();
    private static final ServingsSummary ANY_SERVINGS_SUMMARY = new ServingsSummary();
    private static final TransformationSummary ANY_TRANSFORMATIONS = new TransformationSummary();
    private static final LastNightSummary A_SUMMARY = new LastNightSummary(A_NIGHT, ANY_SERVINGS_SUMMARY,
            ANY_DEPARTURES_SUMMARY, null,
            List.of(), ANY_TRANSFORMATIONS);
    private static final StaffingPolicyTypes A_POLICY = StaffingPolicyTypes.KITCHEN_FIRST;
    private static final NightLog A_NIGHT_LOG = new NightLog(A_NIGHT, new FactLog());

    @Mock
    private InnRepository repository;
    @Mock
    private ConsulateGateway consulateGateway;
    @Mock
    private Inn inn;
    @Mock
    private StaffingPolicyFactory staffingPolicyFactory;
    @Mock
    private StaffingStrategy staffingStrategy;
    @Mock
    private Species species;
    @InjectMocks
    private InnService service;
    private Traveller aTraveller;
    private List<Traveller> aTravellerList;

    @BeforeEach
    void setUp() {
        when(repository.getInn()).thenReturn(inn);
        aTraveller = new Traveller(AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME, species, A_MASS, A_HOME_DIMENSION);
        aTravellerList = List.of(aTraveller);
    }

    @Test
    void whenExecuteNight_thenReturnsCurrentNight() {
        givenAStaffingStrategy();
        when(inn.executeNight(staffingStrategy)).thenReturn(A_NIGHT);

        int currentNight = service.executeNight(A_POLICY);

        assertEquals(A_NIGHT, currentNight);
    }

    @Test
    void whenExecuteNight_thenSavesInn() {
        givenAStaffingStrategy();

        service.executeNight(A_POLICY);

        verify(repository).save(inn);
    }

    @Test
    void whenExecuteNight_thenTransmitsLastNightLogThroughGateway() {
        givenAStaffingStrategy();
        when(inn.getLastNightLog()).thenReturn(A_NIGHT_LOG);

        service.executeNight(A_POLICY);

        verify(consulateGateway).transmitNightLog(A_NIGHT_LOG);
    }

    @Test
    void whenExecuteNight_thenTransmitsNightLogAfterNightIsExecuted() {
        givenAStaffingStrategy();

        service.executeNight(A_POLICY);

        InOrder inOrder = inOrder(inn, consulateGateway);
        inOrder.verify(inn).executeNight(staffingStrategy);
        inOrder.verify(consulateGateway).transmitNightLog(any());
    }

    @Test
    void whenGetInnState_thenReturnsCurrentNight() {
        when(inn.getCurrentNight()).thenReturn(A_NIGHT);

        int innState = service.getInnState();

        assertEquals(A_NIGHT, innState);
    }

    @Test
    void whenGetOrders_thenReturnsProcessedOrderList() {
        when(inn.getOrders()).thenReturn(A_PROCESSED_ORDER_LIST);

        List<ProcessedOrder> orders = service.getOrders();

        assertEquals(A_PROCESSED_ORDER_LIST, orders);
    }

    @Test
    void whenGetSubscriptions_thenReturnsSubscriptionList() {
        when(inn.getSubscriptions()).thenReturn(A_SUBSCRIPTION_LIST);

        List<Subscription> subscriptions = service.getSubscriptions();

        assertEquals(A_SUBSCRIPTION_LIST, subscriptions);
    }

    @Test
    void whenGetPantry_thenReturnPantry() {
        when(inn.getPantry()).thenReturn(A_PANTRY);

        Pantry pantry = service.getPantry();

        assertEquals(A_PANTRY, pantry);
    }

    @Test
    void whenGetDormitory_thenReturnDormitory() {
        when(inn.getDormitory()).thenReturn(DORMITORY);

        Dormitory dormitory = service.getDormitory();

        assertEquals(DORMITORY, dormitory);
    }

    @Test
    void whenGetRejectedAmenities_thenReturnRejectedAmenities() {
        when(inn.getRejectedAmenities()).thenReturn(REJECTED_AMENITIES);

        RejectedAmenities rejectedAmenities = service.getRejectedAmenities();

        assertEquals(REJECTED_AMENITIES, rejectedAmenities);
    }

    @Test
    void whenGetTraveller_thenReturnTraveller() {
        when(inn.getTraveller(AN_EXISTANCE_NUMBER)).thenReturn(aTraveller);

        Traveller traveller = service.getTraveller(AN_EXISTANCE_STRING_NUMBER);

        assertEquals(aTraveller, traveller);
    }

    @Test
    void whenGetStayBreakdown_thenReturnsTheInnsBreakdown() {
        int anAppetite = 3;
        Piece aRate = new Piece(BigDecimal.valueOf(150));
        StayBreakdown theStayBreakdown = new StayBreakdown(AN_EXISTANCE_NUMBER, SHARED_ROOM, anAppetite, aRate,
                List.of(), anAppetite, aRate, List.of());
        when(inn.breakdownStay(AN_EXISTANCE_NUMBER)).thenReturn(theStayBreakdown);

        StayBreakdown stayBreakdown = service.getStayBreakdown(AN_EXISTANCE_STRING_NUMBER);

        assertSame(theStayBreakdown, stayBreakdown);
    }

    @Test
    void whenGetPresentTravellers_thenReturnsTheInnPresentTravellers() {
        when(inn.getPresentTravellers()).thenReturn(aTravellerList);

        PresentTravellers presentTravellers = service.getPresentTravellers();

        assertEquals(aTravellerList, presentTravellers.travellers());
    }

    @Test
    void whenGetPresentTravellers_thenReturnsTheInnPresentMetamorphs() {
        Map<Traveller, Metamorph> presentMetamorphs = Map.of(aTraveller, new Metamorph());
        when(inn.findPresentMetamorphs()).thenReturn(presentMetamorphs);

        PresentTravellers presentTravellers = service.getPresentTravellers();

        assertEquals(presentMetamorphs, presentTravellers.metamorphs());
    }

    @Test
    void whenGetPresentTravellers_thenTheInnIsLoadedOnlyOnce() {
        service.getPresentTravellers();

        verify(repository, times(1)).getInn();
    }

    @Test
    void whenGetLastNight_thenReturnsTheInnLastNightSummary() {
        when(inn.getLastNightSummary()).thenReturn(A_SUMMARY);

        LastNightSummary summary = service.getLastNight();

        assertEquals(A_SUMMARY, summary);
    }

    private void givenAStaffingStrategy() {
        when(staffingPolicyFactory.createStaffingStrategy(A_POLICY)).thenReturn(staffingStrategy);
    }
}
