package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.*;

import static org.junit.jupiter.api.Assertions.*;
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

    @Mock
    private Pantry pantry;
    @Mock
    private Action anAction;
    @Mock
    private Action anotherAction;
    private Inn inn;

    @BeforeEach
    void setUp() {
        inn = new Inn(A_NIGHT, pantry);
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
    void whenActionIsAdded_thenActionIsNotExecutedBeforeNight() {
        inn.addAction(anAction);

        verify(anAction, never()).execute(any());
    }

    @Test
    void givenPendingAction_whenExecuteNight_thenActionIsExecutedWithInnContext() {
        inn.addAction(anAction);

        inn.executeNight();

        verify(anAction).execute(new ActionContext(THE_NEXT_NIGHT, pantry));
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
}
