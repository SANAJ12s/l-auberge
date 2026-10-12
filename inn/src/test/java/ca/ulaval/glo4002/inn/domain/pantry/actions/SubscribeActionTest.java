package ca.ulaval.glo4002.inn.domain.pantry.actions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionStatus;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscribeActionTest {

    private static final String A_SUBSCRIPTION_NAME = "Boucherie";
    private static final FoodType A_FOOD_TYPE = FoodType.MEAT;
    private static final int A_QUANTITY = 10;
    private static final int A_PERIOD = 4;
    private static final int AN_EXECUTION_NIGHT = 5;
    private static final int A_NEGATIVE_QUANTITY = -3;
    private static final int A_NEGATIVE_PERIOD = -1;
    private static final int A_ZERO_PERIOD = 0;
    private static final SubscribeAction A_VALID_ACTION = new SubscribeAction(A_SUBSCRIPTION_NAME, A_FOOD_TYPE,
            A_QUANTITY, A_PERIOD);

    @Mock
    private Pantry pantry;
    @Captor
    private ArgumentCaptor<Subscription> subscriptionCaptor;
    private ActionContext context;

    @BeforeEach
    void setUp() {
        context = new ActionContext(AN_EXECUTION_NIGHT, pantry, new Rooms(), new RejectedRooms(), new Travellers());
    }

    @Test
    void givenValidAction_whenExecuted_thenAddedSubscriptionIsActive() {
        A_VALID_ACTION.execute(context);

        assertEquals(SubscriptionStatus.ACTIVE, addedSubscription().getStatus());
    }

    @Test
    void givenValidAction_whenExecuted_thenAddedSubscriptionCarriesTheActionDetails() {
        A_VALID_ACTION.execute(context);

        Subscription subscription = addedSubscription();
        assertEquals(A_SUBSCRIPTION_NAME, subscription.getName());
        assertEquals(A_FOOD_TYPE, subscription.getFoodType());
        assertEquals(A_QUANTITY, subscription.getQuantity());
        assertEquals(A_PERIOD, subscription.getPeriod());
    }

    @Test
    void givenValidAction_whenExecuted_thenFirstDeliveryIsOnePeriodAfterExecutionNight() {
        A_VALID_ACTION.execute(context);

        assertEquals(AN_EXECUTION_NIGHT + A_PERIOD, addedSubscription().getNextDeliveryNight());
    }

    @Test
    void givenNameAlreadyUsed_whenExecuted_thenAddedSubscriptionIsRefused() {
        when(pantry.hasActiveSubscription(A_SUBSCRIPTION_NAME)).thenReturn(true);

        A_VALID_ACTION.execute(context);

        assertEquals(SubscriptionStatus.REFUSED, addedSubscription().getStatus());
    }

    @Test
    void givenNameAlreadyUsed_whenExecuted_thenRefusalReasonIsNameAlreadyUsed() {
        when(pantry.hasActiveSubscription(A_SUBSCRIPTION_NAME)).thenReturn(true);

        A_VALID_ACTION.execute(context);

        assertEquals(Subscription.NAME_ALREADY_USED, addedSubscription().getRefusalReason());
    }

    @Test
    void givenInvalidFoodType_whenExecuted_thenNoSubscriptionIsAdded() {
        SubscribeAction action = new SubscribeAction(A_SUBSCRIPTION_NAME, FoodType.INVALID, A_QUANTITY, A_PERIOD);

        action.execute(context);

        verify(pantry, never()).addSubscription(any());
    }

    @Test
    void givenNegativeQuantity_whenExecuted_thenNoSubscriptionIsAdded() {
        SubscribeAction action = new SubscribeAction(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_NEGATIVE_QUANTITY,
                A_PERIOD);

        action.execute(context);

        verify(pantry, never()).addSubscription(any());
    }

    @Test
    void givenNegativePeriod_whenExecuted_thenNoSubscriptionIsAdded() {
        SubscribeAction action = new SubscribeAction(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY,
                A_NEGATIVE_PERIOD);

        action.execute(context);

        verify(pantry, never()).addSubscription(any());
    }

    @Test
    void givenZeroPeriod_whenExecuted_thenNoSubscriptionIsAdded() {
        SubscribeAction action = new SubscribeAction(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_ZERO_PERIOD);

        action.execute(context);

        verify(pantry, never()).addSubscription(any());
    }

    private Subscription addedSubscription() {
        verify(pantry).addSubscription(subscriptionCaptor.capture());
        return subscriptionCaptor.getValue();
    }
}
