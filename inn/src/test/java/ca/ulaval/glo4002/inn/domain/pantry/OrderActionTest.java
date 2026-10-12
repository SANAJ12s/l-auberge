package ca.ulaval.glo4002.inn.domain.pantry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class OrderActionTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 12;
    private static final int A_DELIVERY_DELAY = 2;
    private static final int A_NIGHT = 5;
    private static final int A_NEGATIVE_QUANTITY = -3;
    private static final int A_NEGATIVE_DELIVERY_DELAY = -1;
    private static final ProcessedOrder AN_EXECUTED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY, A_NIGHT,
            A_NIGHT + A_DELIVERY_DELAY);

    @Mock
    private Pantry pantry;
    private ActionContext context;

    @BeforeEach
    void setUp() {
        context = new ActionContext(A_NIGHT, pantry, new Rooms(), new RejectedRooms(), new Travellers());
    }

    @Test
    void givenValidOrder_whenExecuted_thenOrderIsAddedToPantryAtThatNight() {
        OrderAction order = new OrderAction(A_FOOD_TYPE, A_QUANTITY, A_DELIVERY_DELAY);

        order.execute(context);

        verify(pantry).addOrder(AN_EXECUTED_ORDER);
    }

    @Test
    void givenInvalidFoodType_whenExecuted_thenOrderIsIgnored() {
        OrderAction order = new OrderAction(FoodType.INVALID, A_QUANTITY, A_DELIVERY_DELAY);

        order.execute(context);

        verify(pantry, never()).addOrder(any());
    }

    @Test
    void givenNegativeQuantity_whenExecuted_thenOrderIsIgnored() {
        OrderAction order = new OrderAction(A_FOOD_TYPE, A_NEGATIVE_QUANTITY, A_DELIVERY_DELAY);

        order.execute(context);

        verify(pantry, never()).addOrder(any());
    }

    @Test
    void givenNegativeDeliveryDelay_whenExecuted_thenOrderIsIgnored() {
        OrderAction order = new OrderAction(A_FOOD_TYPE, A_QUANTITY, A_NEGATIVE_DELIVERY_DELAY);

        order.execute(context);

        verify(pantry, never()).addOrder(any());
    }
}
