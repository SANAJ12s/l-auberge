package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.PlacedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InnTest {

    private static final int FIRST_NIGHT = 0;
    private static final int A_NUMBER = 67;
    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 7;
    private static final int A_DELIVERY_DELAY = 3;
    private static final PlacedOrder A_PLACED_ORDER = new PlacedOrder(A_FOOD_TYPE, A_QUANTITY, A_DELIVERY_DELAY);
    private static final ProcessedOrder A_PROCESSED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY,
            A_NUMBER, A_NUMBER + A_DELIVERY_DELAY);
    private static final List<ProcessedOrder> A_PROCESSED_ORDER_LIST = List.of(A_PROCESSED_ORDER, A_PROCESSED_ORDER);
    private static final int A_NEXT_NUMBER = A_NUMBER + 1;
    private static final ProcessedOrder AN_EXECUTED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY,
            A_NEXT_NUMBER, A_NEXT_NUMBER + A_DELIVERY_DELAY);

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
    void whenOrderIsPlaced_thenOrderIsNotAddedToPantryBeforeNight() {
        innLaterNight.processOrder(A_PLACED_ORDER);

        verify(pantry, never()).addOrder(any());
    }

    @Test
    void givenPlacedOrder_whenExecuteNight_thenOrderIsAddedToPantryAtThatNight() {
        innLaterNight.processOrder(A_PLACED_ORDER);

        innLaterNight.executeNight();

        verify(pantry).addOrder(AN_EXECUTED_ORDER);
    }

    @Test
    void givenPlacedOrder_whenExecuteNightTwice_thenOrderIsExecutedOnce() {
        innLaterNight.processOrder(A_PLACED_ORDER);

        innLaterNight.executeNight();
        innLaterNight.executeNight();

        verify(pantry, times(1)).addOrder(any());
    }

    @Test
    void whenExecuteNight_thenStocksDeliveriesBeforeDiscardingExpired() {
        innLaterNight.executeNight();

        InOrder inOrder = inOrder(pantry);
        inOrder.verify(pantry).stockDeliveries(A_NEXT_NUMBER);
        inOrder.verify(pantry).discardExpired(A_NEXT_NUMBER);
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
}
