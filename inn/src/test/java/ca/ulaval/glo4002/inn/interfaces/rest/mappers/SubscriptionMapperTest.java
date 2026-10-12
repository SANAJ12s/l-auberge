package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionStatus;
import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.SubscribeAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.SubscriptionRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry.SubscriptionResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SubscriptionMapperTest {

    private static final String A_SUBSCRIPTION_NAME = "Boucherie";
    private static final FoodType A_FOOD_TYPE = FoodType.MEAT;
    private static final String AN_UNKNOWN_FOOD_TYPE = "CHOCOLATE";
    private static final int A_QUANTITY = 10;
    private static final int A_PERIOD = 4;
    private static final int AN_EXECUTION_NIGHT = 1;
    private static final int A_NEXT_DELIVERY_NIGHT = 5;
    private static final SubscriptionRequest A_SUBSCRIPTION_REQUEST = new SubscriptionRequest(A_SUBSCRIPTION_NAME,
            A_FOOD_TYPE.toString(), A_QUANTITY, A_PERIOD);
    private static final SubscribeAction A_SUBSCRIPTION_ACTION = new SubscribeAction(A_SUBSCRIPTION_NAME,
            A_FOOD_TYPE, A_QUANTITY, A_PERIOD);
    private static final CancelSubscriptionAction A_CANCELLATION = new CancelSubscriptionAction(A_SUBSCRIPTION_NAME);

    private final SubscriptionMapper mapper = new SubscriptionMapper();

    @Test
    void whenSubscriptionIsMapped_thenAllFieldsAreMapped() {
        Subscription subscription = new Subscription(
                A_SUBSCRIPTION_NAME,
                A_FOOD_TYPE,
                A_QUANTITY,
                A_PERIOD,
                AN_EXECUTION_NIGHT);

        SubscriptionResponse response = mapper.toResponse(List.of(subscription)).getFirst();

        assertEquals(A_SUBSCRIPTION_NAME, response.subscriptionName());
        assertEquals(A_FOOD_TYPE.toString(), response.foodType());
        assertEquals(A_QUANTITY, response.quantity());
        assertEquals(A_PERIOD, response.period());
        assertEquals(SubscriptionStatus.ACTIVE.toString(), response.status());
        assertNull(response.refusalReason());
        assertEquals(A_NEXT_DELIVERY_NIGHT, response.nextDeliveryNight());
    }

    @Test
    void givenCancelledSubscription_whenMapped_thenNextDeliveryNightIsNull() {
        Subscription subscription = new Subscription(
                A_SUBSCRIPTION_NAME,
                A_FOOD_TYPE,
                A_QUANTITY,
                A_PERIOD,
                AN_EXECUTION_NIGHT);
        subscription.cancel();

        SubscriptionResponse response = mapper.toResponse(List.of(subscription)).getFirst();

        assertNull(response.nextDeliveryNight());
    }

    @Test
    void whenRequestIsMapped_thenActionCarriesTheRequestDetails() {
        SubscribeAction action = mapper.toAction(A_SUBSCRIPTION_REQUEST);

        assertEquals(A_SUBSCRIPTION_ACTION, action);
    }

    @Test
    void givenUnknownFoodType_whenRequestIsMapped_thenFoodTypeIsInvalid() {
        SubscriptionRequest request = new SubscriptionRequest(A_SUBSCRIPTION_NAME, AN_UNKNOWN_FOOD_TYPE, A_QUANTITY,
                A_PERIOD);

        SubscribeAction action = mapper.toAction(request);

        assertEquals(FoodType.INVALID, action.foodType());
    }

    @Test
    void whenCancellationIsMapped_thenActionCarriesTheSubscriptionName() {
        CancelSubscriptionAction action = mapper.toAction(A_SUBSCRIPTION_NAME);

        assertEquals(A_CANCELLATION, action);
    }
}
