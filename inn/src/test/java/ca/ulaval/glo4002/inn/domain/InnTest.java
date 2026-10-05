package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InnTest {

    private static final int FIRST_NIGHT = 0;
    private static final int A_NUMBER = 67;
    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 7;
    private static final int A_DELIVERY_DELAY = 3;
    private static final String A_SUBSCRIPTION_NAME = "Boucherie";
    private static final int A_PERIOD = 4;
    private static final int AN_EXECUTION_NIGHT = 1;
    private static final PlacedOrder A_PLACED_ORDER = new PlacedOrder(A_FOOD_TYPE, A_QUANTITY, A_DELIVERY_DELAY);
    private static final ProcessedOrder A_PROCESSED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY,
            A_NUMBER, A_NUMBER + A_DELIVERY_DELAY);
    private static final List<ProcessedOrder> A_PROCESSED_ORDER_LIST = List.of(A_PROCESSED_ORDER, A_PROCESSED_ORDER);

    private static Subscription createSubscription() {
        return new Subscription(
                A_SUBSCRIPTION_NAME,
                A_FOOD_TYPE,
                A_QUANTITY,
                A_PERIOD,
                AN_EXECUTION_NIGHT);
    }

    @Mock
    private Pantry pantry;
    @InjectMocks
    private Inn innFirstNight;
    @InjectMocks
    private Inn innLaterNight;

    @BeforeEach
    void setUp() {
        innFirstNight = new Inn(FIRST_NIGHT, pantry);
        innLaterNight = new Inn(A_NUMBER, pantry);
    }

    @Test
    void givenNewInn_whenGetNight_thenNightNumber0() {
        Inn newInn = new Inn();

        Assertions.assertEquals(FIRST_NIGHT, newInn.getCurrentNight());
    }

    @Test
    void whenExecuteNight_thenNightNumberIncrements() {
        int night1 = innFirstNight.executeNight();
        int night2 = innFirstNight.executeNight();

        Assertions.assertEquals(1, night1);
        Assertions.assertEquals(2, night2);
    }

    @Test
    void whenOrderIsPlaced_thenOrderIsProcessed() {
        ProcessedOrder processedOrder = innLaterNight.processOrder(A_PLACED_ORDER);

        assertEquals(A_PROCESSED_ORDER, processedOrder);
    }

    @Test
    void whenOrderIsProcessed_thenAddsDeliveryDelayToDeliveryNight() {
        ProcessedOrder processedOrder = innLaterNight.processOrder(A_PLACED_ORDER);

        assertEquals(
                innLaterNight.getCurrentNight() + A_PLACED_ORDER.deliveryDelay(),
                processedOrder.deliveryNight());
    }

    @Test
    void whenGetOrders_thenDelegateToPantry() {
        innFirstNight.getOrders();

        verify(pantry).getOrders();
    }

    @Test
    void whenGetOrders_thenProcessedOrdersAreReturned() {
        when(pantry.getOrders()).thenReturn(A_PROCESSED_ORDER_LIST);
        List<ProcessedOrder> orders = innFirstNight.getOrders();

        assertEquals(A_PROCESSED_ORDER_LIST, orders);
    }

    @Test
    void givenSubscription_whenGetSubscriptions_thenSubscriptionIsReturned() {
        Subscription subscription = new Subscription(
                "Boucherie",
                FoodType.MEAT,
                10,
                4,
                1);
        innFirstNight.addSubscription(subscription);

        List<Subscription> subscriptions = innFirstNight.getSubscriptions();

        assertEquals(List.of(subscription), subscriptions);
    }

    @Test
    void givenSubscriptionNameAlreadyExists_whenAddSubscription_thenSubscriptionIsRefused() {
        Inn inn = new Inn();
        Subscription subscription = createSubscription();
        Subscription sameNameSubscription = createSubscription();
        inn.addSubscription(subscription);

        inn.addSubscription(sameNameSubscription);

        assertEquals(2, inn.getSubscriptions().size());
        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());
        assertEquals(SubscriptionStatus.REFUSED, sameNameSubscription.getStatus());
    }

    @Test
    void givenActiveSubscription_whenCancellingSubscription_thenSubscriptionIsCancelled() {
        Inn inn = new Inn();
        Subscription subscription = new Subscription(
                "Boucherie",
                FoodType.MEAT,
                10,
                4,
                1);
        inn.addSubscription(subscription);

        inn.cancelSubscription("Boucherie");

        assertEquals(SubscriptionStatus.CANCELLED, subscription.getStatus());
    }

    @Test
    void givenCancellationIsPending_whenExecutingNight_thenSubscriptionIsCancelled() {
        Inn inn = new Inn();
        Subscription subscription = new Subscription(
                "Boucherie",
                FoodType.MEAT,
                10,
                4,
                1);
        inn.addSubscription(subscription);

        inn.addSubscriptionCancellation("Boucherie");

        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());

        inn.executeNight();

        assertEquals(SubscriptionStatus.CANCELLED, subscription.getStatus());
    }

    @Test
    void givenNonexistingSubscription_whenCancellationIsExecuted_thenNothingHappens() {
        Inn inn = new Inn();

        inn.addSubscriptionCancellation("Inexistante");

        assertDoesNotThrow(inn::executeNight);
    }

    @Test
    void givenCancelledSubscription_whenCancellationIsExecuted_thenSubscriptionIsCancelled() {
        Inn inn = new Inn();
        Subscription subscription = new Subscription(
                "Boucherie",
                FoodType.MEAT,
                10,
                4,
                1);
        inn.addSubscription(subscription);
        subscription.cancel();

        inn.addSubscriptionCancellation("Boucherie");
        inn.executeNight();

        assertEquals(SubscriptionStatus.CANCELLED, subscription.getStatus());
        assertNull(subscription.getNextDeliveryNight());
    }
}
