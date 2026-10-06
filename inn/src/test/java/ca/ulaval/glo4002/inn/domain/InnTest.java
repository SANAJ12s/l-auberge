package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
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
    private static final int A_NEXT_NUMBER = A_NUMBER + 1;
    private static final ProcessedOrder AN_EXECUTED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY,
            A_NEXT_NUMBER, A_NEXT_NUMBER + A_DELIVERY_DELAY);

    @Mock
    private Pantry pantry;
    private Inn inn;

    @BeforeEach
    void setUp() {
        inn = new Inn(A_NUMBER, pantry);
    }

    @Test
    void givenNewInn_whenGetNight_thenNightNumber0() {
        Inn newInn = new Inn();

        assertEquals(FIRST_NIGHT, newInn.getCurrentNight());
    }

    @Test
    void whenExecuteNight_thenNightNumberIncrements() {
        Inn innFirstNight = new Inn(FIRST_NIGHT, pantry);

        int night1 = innFirstNight.executeNight();
        int night2 = innFirstNight.executeNight();

        assertEquals(1, night1);
        assertEquals(2, night2);
    }

    @Test
    void whenOrderIsPlaced_thenOrderIsNotAddedToPantryBeforeNight() {
        inn.placedOrder(A_PLACED_ORDER);

        verify(pantry, never()).addOrder(any());
    }

    @Test
    void givenPlacedOrder_whenExecuteNight_thenOrderIsAddedToPantryAtThatNight() {
        inn.placedOrder(A_PLACED_ORDER);

        inn.executeNight();

        verify(pantry).addOrder(AN_EXECUTED_ORDER);
    }

    @Test
    void givenPlacedOrder_whenExecuteNightTwice_thenOrderIsExecutedOnce() {
        inn.placedOrder(A_PLACED_ORDER);

        inn.executeNight();
        inn.executeNight();

        verify(pantry, times(1)).addOrder(any());
    }

    @Test
    void whenExecuteNight_thenStocksDeliveriesBeforeDiscardingExpired() {
        inn.executeNight();

        InOrder inOrder = inOrder(pantry);
        inOrder.verify(pantry).stockDeliveries(A_NEXT_NUMBER);
        inOrder.verify(pantry).discardExpired(A_NEXT_NUMBER);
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
    void givenSubscription_whenGetSubscriptions_thenSubscriptionIsReturned() {
        SubscriptionAction subscription = new SubscriptionAction(
                "Boucherie",
                FoodType.MEAT,
                10,
                4);
        inn.addSubscriptionAction(subscription);
        inn.executeNight();

        List<Subscription> subscriptions = inn.getSubscriptions();

        assertEquals("Boucherie", subscriptions.getFirst().getName());
    }

    /*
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
    */
}
