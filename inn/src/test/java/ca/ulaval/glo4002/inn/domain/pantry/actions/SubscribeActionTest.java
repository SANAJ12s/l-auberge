package ca.ulaval.glo4002.inn.domain.pantry.actions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SubscribeActionTest {

    private static final String A_SUBSCRIPTION_NAME = "Boucherie";
    private static final FoodType A_FOOD_TYPE = FoodType.MEAT;
    private static final int A_QUANTITY = 10;
    private static final int A_PERIOD = 4;

    @Mock
    private Inn inn;

    @Test
    void whenExecuted_thenInnSubscribes() {
        SubscribeAction action = new SubscribeAction(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD);

        action.execute(inn);

        verify(inn).subscribe(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD);
    }
}
