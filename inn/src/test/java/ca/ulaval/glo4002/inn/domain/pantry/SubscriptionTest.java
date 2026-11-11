package ca.ulaval.glo4002.inn.domain.pantry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubscriptionTest {

    private static final String A_SUBSCRIPTION_NAME = "Boucherie";
    private static final FoodType A_FOOD_TYPE = FoodType.MEAT;
    private static final int A_QUANTITY = 10;
    private static final int A_PERIOD = 4;
    private static final int NO_QUANTITY = 0;
    private static final int NO_PERIOD = 0;
    private static final int AN_EXECUTION_NIGHT = 1;
    private static final int EXPECTED_NEXT_DELIVERY_NIGHT = 5;

    private Subscription subscription;

    @BeforeEach
    void setUp() {
        subscription = new Subscription(
                A_SUBSCRIPTION_NAME,
                A_FOOD_TYPE,
                A_QUANTITY,
                A_PERIOD,
                AN_EXECUTION_NIGHT);
    }

    @Test
    void givenSubscriptionExecutedAtNight_whenCreated_thenNextDeliveryIsOnePeriodLater() {
        assertEquals(EXPECTED_NEXT_DELIVERY_NIGHT, subscription.getNextDeliveryNight());
    }

    @Test
    void whenSubscriptionIsCreated_thenStatusIsActive() {
        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());
    }

    @Test
    void whenSubscriptionIsCancelled_thenStatusIsCancelled() {
        subscription.cancel();

        assertEquals(SubscriptionStatus.CANCELLED, subscription.getStatus());
    }

    @Test
    void whenSubscriptionIsCancelled_thenNextDeliveryNightIsNull() {
        subscription.cancel();

        assertNull(subscription.getNextDeliveryNight());
    }

    @Test
    void givenDeliveryNight_whenDeliveryIsProcessed_thenNextDeliveryIsOnePeriodLater() {
        subscription.processDelivery();

        assertEquals(9, subscription.getNextDeliveryNight());
    }

    @Test
    void givenNextDeliveryNight_whenCheckingIfDue_thenSubscriptionIsDue() {
        assertTrue(subscription.isDueAt(EXPECTED_NEXT_DELIVERY_NIGHT));
    }

    @Test
    void givenAnotherNight_whenCheckingIfDue_thenSubscriptionIsNotDue() {
        assertFalse(subscription.isDueAt(AN_EXECUTION_NIGHT));
    }

    @Test
    void givenCancelledSubscription_whenCheckingIfDue_thenSubscriptionIsNotDue() {
        subscription.cancel();

        assertFalse(subscription.isDueAt(EXPECTED_NEXT_DELIVERY_NIGHT));
    }

    @Test
    void givenRefusedSubscription_whenCheckingIfDue_thenSubscriptionIsNotDue() {
        subscription.refuse(SubscriptionRefusal.SUBSCRIPTION_NAME_ALREADY_USED);

        assertFalse(subscription.isDueAt(EXPECTED_NEXT_DELIVERY_NIGHT));
    }

    @Test
    void whenCheckingValidity_thenWellFormedSubscriptionIsValid() {
        assertTrue(subscription.isValid());
    }

    @Test
    void givenInvalidFoodType_whenCheckingValidity_thenSubscriptionIsInvalid() {
        Subscription invalidSubscription = aSubscription(FoodType.INVALID, A_QUANTITY, A_PERIOD);

        assertFalse(invalidSubscription.isValid());
    }

    @Test
    void givenZeroQuantity_whenCheckingValidity_thenSubscriptionIsInvalid() {
        Subscription invalidSubscription = aSubscription(A_FOOD_TYPE, NO_QUANTITY, A_PERIOD);

        assertFalse(invalidSubscription.isValid());
    }

    @Test
    void givenZeroPeriod_whenCheckingValidity_thenSubscriptionIsInvalid() {
        Subscription invalidSubscription = aSubscription(A_FOOD_TYPE, A_QUANTITY, NO_PERIOD);

        assertFalse(invalidSubscription.isValid());
    }

    private Subscription aSubscription(FoodType foodType, int quantity, int period) {
        return new Subscription(A_SUBSCRIPTION_NAME, foodType, quantity, period, AN_EXECUTION_NIGHT);
    }
}
