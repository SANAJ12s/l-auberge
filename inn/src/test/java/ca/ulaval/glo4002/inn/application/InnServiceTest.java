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
import ca.ulaval.glo4002.inn.domain.pantry.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.OrderAction;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionAction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InnServiceTest {

    private static final int A_NIGHT = 67;
    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 7;
    private static final int A_DELIVERY_DELAY = 3;
    private static final int A_ORDERED_AT_NIGHT = 34000;
    private static final int A_DELIVERY_NIGHT = 67;
    private static final String A_SUBSCRIPTION_NAME = "Boucherie";
    private static final int A_PERIOD = 4;
    private static final int AN_EXECUTION_NIGHT = 1;
    private static final OrderAction AN_ORDER_ACTION = new OrderAction(A_FOOD_TYPE, A_QUANTITY, A_DELIVERY_DELAY);
    private static final ProcessedOrder A_PROCESSED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY,
            A_ORDERED_AT_NIGHT, A_DELIVERY_NIGHT);
    private static final List<ProcessedOrder> A_PROCESSED_ORDER_LIST = List.of(A_PROCESSED_ORDER, A_PROCESSED_ORDER);
    private static final Subscription A_SUBSCRIPTION = new Subscription(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY,
            A_PERIOD, AN_EXECUTION_NIGHT);
    private static final List<Subscription> A_SUBSCRIPTION_LIST = List.of(A_SUBSCRIPTION);
    private static final SubscriptionAction A_SUBSCRIPTION_ACTION = new SubscriptionAction(A_SUBSCRIPTION_NAME,
            A_FOOD_TYPE, A_QUANTITY, A_PERIOD);
    private static final CancelSubscriptionAction A_CANCELLATION = new CancelSubscriptionAction(A_SUBSCRIPTION_NAME);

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
        when(inn.executeNight()).thenReturn(A_NIGHT);

        int currentNight = service.executeNight();

        assertEquals(A_NIGHT, currentNight);
    }

    @Test
    void whenExecuteNight_thenSavesInn() {
        service.executeNight();

        verify(repository).save(inn);
    }

    @Test
    void whenGetInnState_thenReturnsCurrentNight() {
        when(inn.getCurrentNight()).thenReturn(A_NIGHT);

        int innState = service.getInnState();

        assertEquals(A_NIGHT, innState);
    }

    @Test
    void whenOrderPlaced_thenDelegateToInn() {
        service.processOrder(AN_ORDER_ACTION);

        verify(inn).addAction(AN_ORDER_ACTION);
    }

    @Test
    void whenOrderPlaced_thenSavesInn() {
        service.processOrder(AN_ORDER_ACTION);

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
    void whenSubscriptionCreated_thenDelegateToInn() {
        service.createSubscription(A_SUBSCRIPTION_ACTION);

        verify(inn).addAction(A_SUBSCRIPTION_ACTION);
    }

    @Test
    void whenSubscriptionCreated_thenSavesInn() {
        service.createSubscription(A_SUBSCRIPTION_ACTION);

        verify(repository).save(inn);
    }

    @Test
    void whenSubscriptionCancelled_thenDelegateToInn() {
        service.cancelSubscription(A_CANCELLATION);

        verify(inn).addAction(A_CANCELLATION);
    }

    @Test
    void whenSubscriptionCancelled_thenSavesInn() {
        service.cancelSubscription(A_CANCELLATION);

        verify(repository).save(inn);
    }
}
