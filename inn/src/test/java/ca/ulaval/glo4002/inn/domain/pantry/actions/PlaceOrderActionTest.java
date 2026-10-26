package ca.ulaval.glo4002.inn.domain.pantry.actions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PlaceOrderActionTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 12;
    private static final int A_DELIVERY_DELAY = 2;

    @Mock
    private Inn inn;

    @Test
    void whenExecuted_thenInnPlacesOrder() {
        PlaceOrderAction order = new PlaceOrderAction(A_FOOD_TYPE, A_QUANTITY, A_DELIVERY_DELAY);

        order.execute(inn);

        verify(inn).placeOrder(A_FOOD_TYPE, A_QUANTITY, A_DELIVERY_DELAY);
    }
}
