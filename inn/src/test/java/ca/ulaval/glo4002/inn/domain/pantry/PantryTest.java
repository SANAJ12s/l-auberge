package ca.ulaval.glo4002.inn.domain.pantry;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class PantryTest {

    private static final FoodType A_FOOD_TYPE = FoodType.MEAT;
    private static final int A_QUANTITY = 20;
    private static final int A_NIGHT_ORDERED = 67;
    private static final int A_DELIVERY_NIGHT = 256;
    private static final ProcessedOrder PROCESSED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY, A_NIGHT_ORDERED,
            A_DELIVERY_NIGHT);

    private final Pantry pantry = new Pantry();

    @Test
    void whenOrderIsPlaced_OrderIsSaved() {
        pantry.addOrder(PROCESSED_ORDER);

        Assertions.assertEquals(PROCESSED_ORDER, pantry.getOrders().getFirst());
    }
}
