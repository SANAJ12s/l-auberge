
package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.kitchen.Kitchen;
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenAssignment;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PantryTest {

    private static final FoodType A_FOOD_TYPE = FoodType.MEAT;
    private static final FoodType ANOTHER_FOOD_TYPE = FoodType.PLANT;
    private static final FoodType A_THIRD_FOOD_TYPE = FoodType.MINERAL;
    private static final int A_QUANTITY = 20;
    private static final int A_RECEIVED_QUANTITY = 15;
    private static final int A_NIGHT_ORDERED = 67;
    private static final int A_DELIVERY_NIGHT = 256;

    private static final ProcessedOrder PROCESSED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY, A_NIGHT_ORDERED,
            A_DELIVERY_NIGHT);

    private static final ProcessedOrder AN_ORDER_FOR_A_NIGHT = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY,
            A_NIGHT_ORDERED, A_DELIVERY_NIGHT);

    private static final ProcessedOrder AN_ORDER_FOR_THE_NIGHT_AFTER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY,
            A_NIGHT_ORDERED, A_DELIVERY_NIGHT + 1);

    private static final ProcessedOrder ANOTHER_ORDER_FOR_THE_SAME_NIGHT = new ProcessedOrder(FoodType.PLANT,
            A_QUANTITY, A_NIGHT_ORDERED, A_DELIVERY_NIGHT);

    private static final int PLANT_MAX_CAPACITY = 40;
    private static final int MEAT_MAX_CAPACITY = 30;
    private static final int MINERAL_MAX_CAPACITY = 100;

    private static final String A_SUBSCRIPTION_NAME = "Boucherie";
    private static final String AN_UNKNOWN_SUBSCRIPTION_NAME = "Inexistante";
    private static final int A_PERIOD = 4;
    private static final int A_ZERO_QUANTITY = 0;
    private static final int A_ZERO_PERIOD = 0;
    private static final int AN_EXECUTION_NIGHT = 1;
    private static final int A_SUBSCRIPTION_DELIVERY_NIGHT = AN_EXECUTION_NIGHT + A_PERIOD;
    private static final List<ProcessedOrder> EMPTY_ORDER_LIST = List.of();
    private static final List<Subscription> EMPTY_SUBSCRIPTION_LIST = List.of();

    private static final int TONIGHT = 4;
    private static final int AN_EXPIRING_STOCK = 10;
    private static final int A_FRESH_STOCK_AS_LARGE = AN_EXPIRING_STOCK;
    private static final int A_LARGER_FRESH_STOCK = 30;
    private static final int NO_STOCK = 0;
    private static final int NOTHING_EXPIRING = 0;

    private Subscription subscription;

    @Mock
    private Kitchen kitchen;

    @Mock
    private Employee cook;

    @Mock
    private Kitchen anotherKitchen;

    @Mock
    private Kitchen thirdKitchen;

    private Pantry pantry;

    @BeforeEach
    void setUp() {
        pantry = new Pantry(
                EMPTY_ORDER_LIST,
                EMPTY_SUBSCRIPTION_LIST,
                new EnumMap<>(Map.of(
                        A_FOOD_TYPE, kitchen,
                        ANOTHER_FOOD_TYPE, anotherKitchen,
                        A_THIRD_FOOD_TYPE, thirdKitchen)));

        subscription = new Subscription(
                A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD, AN_EXECUTION_NIGHT);
    }

    @Test
    void whenOrderIsPlaced_thenOrderIsSaved() {
        pantry.addOrder(PROCESSED_ORDER);

        assertEquals(PROCESSED_ORDER, pantry.getOrders().getFirst());
    }

    @Test
    void givenZeroQuantity_whenOrderIsPlaced_thenOrderIsIgnored() {
        pantry.addOrder(new ProcessedOrder(
                A_FOOD_TYPE, A_ZERO_QUANTITY, A_NIGHT_ORDERED, A_DELIVERY_NIGHT));

        assertTrue(pantry.getOrders().isEmpty());
    }

    @Test
    void givenDeliveryBeforeTheOrder_whenOrderIsPlaced_thenOrderIsIgnored() {
        pantry.addOrder(new ProcessedOrder(
                A_FOOD_TYPE, A_QUANTITY, A_NIGHT_ORDERED, A_NIGHT_ORDERED - 1));

        assertTrue(pantry.getOrders().isEmpty());
    }

    @Test
    void givenOrdersWithDifferentDeliveryNights_whenGettingOrders_thenOrdersAreSortedByDeliveryNight() {
        pantry.addOrder(AN_ORDER_FOR_THE_NIGHT_AFTER);
        pantry.addOrder(AN_ORDER_FOR_A_NIGHT);

        assertEquals(
                List.of(AN_ORDER_FOR_A_NIGHT, AN_ORDER_FOR_THE_NIGHT_AFTER),
                pantry.getOrders());
    }

    @Test
    void givenOrdersWithSameDeliveryNight_whenGettingOrders_thenOrdersKeepTheirExecutionOrder() {
        pantry.addOrder(AN_ORDER_FOR_A_NIGHT);
        pantry.addOrder(ANOTHER_ORDER_FOR_THE_SAME_NIGHT);

        assertEquals(
                List.of(AN_ORDER_FOR_A_NIGHT, ANOTHER_ORDER_FOR_THE_SAME_NIGHT),
                pantry.getOrders());
    }

    @Test
    void whenPantryIsCreated_thenItHasAKitchenForEachFoodTypeInOrder() {
        Pantry defaultPantry = new Pantry();

        assertEquals(
                List.of(FoodType.PLANT, FoodType.MEAT, FoodType.MINERAL),
                List.copyOf(defaultPantry.getKitchens().keySet()));
    }

    @Test
    void whenPantryIsCreated_thenKitchensHaveTheirMaxCapacity() {
        Pantry defaultPantry = new Pantry();

        assertEquals(PLANT_MAX_CAPACITY,
                defaultPantry.getFoodReserves().get(FoodType.PLANT).getMaxFoodCapacity());

        assertEquals(MEAT_MAX_CAPACITY,
                defaultPantry.getFoodReserves().get(FoodType.MEAT).getMaxFoodCapacity());

        assertEquals(MINERAL_MAX_CAPACITY,
                defaultPantry.getFoodReserves().get(FoodType.MINERAL).getMaxFoodCapacity());
    }

    @Test
    void givenDeliveryNight_whenStockingDeliveries_thenOrderIsStockedInTheKitchenOfItsFoodType() {
        pantry.addOrder(PROCESSED_ORDER);

        pantry.stockDeliveries(PROCESSED_ORDER.deliveryNight());

        verify(kitchen).stock(PROCESSED_ORDER.quantity(), PROCESSED_ORDER.deliveryNight());
        verify(anotherKitchen, never()).stock(anyInt(), anyInt());
    }

    @Test
    void givenDeliveryNight_whenStockingDeliveries_thenOrderIsNoLongerOnTheWay() {
        pantry.addOrder(PROCESSED_ORDER);

        pantry.stockDeliveries(PROCESSED_ORDER.deliveryNight());

        assertTrue(pantry.getOrders().isEmpty());
    }

    @Test
    void givenOrdersForDifferentNights_whenStockingDeliveries_thenOnlyTonightsOrderLeavesTheWay() {
        pantry.addOrder(AN_ORDER_FOR_A_NIGHT);
        pantry.addOrder(AN_ORDER_FOR_THE_NIGHT_AFTER);

        pantry.stockDeliveries(AN_ORDER_FOR_A_NIGHT.deliveryNight());

        assertEquals(List.of(AN_ORDER_FOR_THE_NIGHT_AFTER), pantry.getOrders());
    }

    @Test
    void givenNightBeforeDelivery_whenStockingDeliveries_thenNothingIsStocked() {
        pantry.addOrder(PROCESSED_ORDER);

        pantry.stockDeliveries(PROCESSED_ORDER.deliveryNight() - 1);

        verify(kitchen, never()).stock(anyInt(), anyInt());
    }

    @Test
    void whenSubscriptionIsAdded_thenSubscriptionIsSaved() {
        pantry.addSubscription(subscription);

        assertEquals(List.of(subscription), pantry.getSubscriptions());
    }

    @Test
    void givenZeroQuantity_whenSubscriptionIsAdded_thenSubscriptionIsIgnored() {
        pantry.addSubscription(new Subscription(
                A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_ZERO_QUANTITY, A_PERIOD, AN_EXECUTION_NIGHT));

        assertTrue(pantry.getSubscriptions().isEmpty());
    }

    @Test
    void givenZeroPeriod_whenSubscriptionIsAdded_thenSubscriptionIsIgnored() {
        pantry.addSubscription(new Subscription(
                A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_ZERO_PERIOD, AN_EXECUTION_NIGHT));

        assertTrue(pantry.getSubscriptions().isEmpty());
    }

    @Test
    void givenNameAlreadyActive_whenSubscriptionIsAdded_thenSubscriptionIsRefused() {
        Subscription sameNameSubscription = new Subscription(
                A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD, AN_EXECUTION_NIGHT);

        pantry.addSubscription(subscription);
        pantry.addSubscription(sameNameSubscription);

        assertEquals(SubscriptionStatus.REFUSED, sameNameSubscription.getStatus());
    }

    @Test
    void givenNameAlreadyActive_whenSubscriptionIsAdded_thenRefusalReasonIsNameAlreadyUsed() {
        Subscription sameNameSubscription = new Subscription(
                A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD, AN_EXECUTION_NIGHT);

        pantry.addSubscription(subscription);
        pantry.addSubscription(sameNameSubscription);

        assertEquals(
                SubscriptionRefusal.SUBSCRIPTION_NAME_ALREADY_USED,
                sameNameSubscription.getRefusalReason());
    }

    @Test
    void givenActiveSubscription_whenCancellingSubscription_thenSubscriptionIsCancelled() {
        pantry.addSubscription(subscription);

        pantry.cancelSubscription(A_SUBSCRIPTION_NAME);

        assertEquals(SubscriptionStatus.CANCELLED, subscription.getStatus());
    }

    @Test
    void givenNoSubscriptionWithThatName_whenCancellingSubscription_thenNothingIsCancelled() {
        pantry.addSubscription(subscription);

        pantry.cancelSubscription(AN_UNKNOWN_SUBSCRIPTION_NAME);

        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());
    }

    @Test
    void givenCancelledSubscription_whenCancellingSubscription_thenSubscriptionStaysCancelled() {
        pantry.addSubscription(subscription);
        subscription.cancel();

        pantry.cancelSubscription(A_SUBSCRIPTION_NAME);

        assertEquals(SubscriptionStatus.CANCELLED, subscription.getStatus());
        assertNull(subscription.getNextDeliveryNight());
    }

    @Test
    void givenSubscriptionDueTonight_whenStockingDeliveries_thenItIsNoLongerDueTonight() {
        pantry.addSubscription(subscription);

        pantry.stockDeliveries(A_SUBSCRIPTION_DELIVERY_NIGHT);

        assertFalse(subscription.isDueAt(A_SUBSCRIPTION_DELIVERY_NIGHT));
    }

    @Test
    void givenCancelledSubscription_whenStockingDeliveriesOnItsDeliveryNight_thenNothingIsStocked() {
        pantry.addSubscription(subscription);
        subscription.cancel();

        pantry.stockDeliveries(A_SUBSCRIPTION_DELIVERY_NIGHT);

        verify(kitchen, never()).stock(anyInt(), anyInt());
    }

    @Test
    void givenActiveSubscription_whenCheckingIfNameIsUsed_thenNameIsUsed() {
        pantry.addSubscription(subscription);

        assertTrue(pantry.hasActiveSubscription(A_SUBSCRIPTION_NAME));
    }

    @Test
    void givenCancelledSubscription_whenCheckingIfNameIsUsed_thenNameIsFree() {
        pantry.addSubscription(subscription);
        subscription.cancel();

        assertFalse(pantry.hasActiveSubscription(A_SUBSCRIPTION_NAME));
    }

    @Test
    void givenRenewedSubscriptionName_whenCancellingSubscription_thenActiveSubscriptionIsCancelled() {
        Subscription renewedSubscription = new Subscription(
                A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD, AN_EXECUTION_NIGHT);

        pantry.addSubscription(subscription);
        subscription.cancel();
        pantry.addSubscription(renewedSubscription);

        pantry.cancelSubscription(A_SUBSCRIPTION_NAME);

        assertEquals(SubscriptionStatus.CANCELLED, renewedSubscription.getStatus());
    }

    @Test
    void givenRefusedSubscription_whenCancellingSubscription_thenSubscriptionStaysRefused() {
        pantry.addSubscription(subscription);
        subscription.refuse(SubscriptionRefusal.SUBSCRIPTION_NAME_ALREADY_USED);

        pantry.cancelSubscription(A_SUBSCRIPTION_NAME);

        assertEquals(SubscriptionStatus.REFUSED, subscription.getStatus());
    }

    @Test
    void whenDiscardingExpired_thenEveryKitchenDiscardsItsExpiredFood() {
        pantry.discardExpired(A_DELIVERY_NIGHT);

        verify(kitchen).discardExpiredIfNotFresh(A_DELIVERY_NIGHT);
        verify(anotherKitchen).discardExpiredIfNotFresh(A_DELIVERY_NIGHT);
    }

    @Test
    void givenHalfOfTheStockExpiring_whenHalfOrMoreExpires_thenTrue() {
        givenKitchen(kitchen, AN_EXPIRING_STOCK, AN_EXPIRING_STOCK);
        givenKitchen(anotherKitchen, A_FRESH_STOCK_AS_LARGE, NOTHING_EXPIRING);

        boolean halfOrMoreExpires = pantry.halfOrMoreExpires(TONIGHT);

        assertTrue(halfOrMoreExpires);
    }

    @Test
    void givenLessThanHalfOfAllKitchensExpiring_whenHalfOrMoreExpires_thenFalse() {
        givenKitchen(kitchen, AN_EXPIRING_STOCK, AN_EXPIRING_STOCK);
        givenKitchen(anotherKitchen, A_LARGER_FRESH_STOCK, NOTHING_EXPIRING);

        boolean halfOrMoreExpires = pantry.halfOrMoreExpires(TONIGHT);

        assertFalse(halfOrMoreExpires);
    }

    @Test
    void givenAnEmptyPantry_whenHalfOrMoreExpires_thenFalse() {
        givenKitchen(kitchen, NO_STOCK, NOTHING_EXPIRING);
        givenKitchen(anotherKitchen, NO_STOCK, NOTHING_EXPIRING);

        boolean halfOrMoreExpires = pantry.halfOrMoreExpires(TONIGHT);

        assertFalse(halfOrMoreExpires);
    }

    @Test
    void whenServingAPortion_thenReturnsWhatTheKitchenOfItsFoodTypeSent() {
        when(kitchen.sendFoodToOccupant(A_QUANTITY)).thenReturn(A_RECEIVED_QUANTITY);

        ServedPortion servedPortion = pantry.serve(new Portion(A_FOOD_TYPE, A_QUANTITY));

        assertEquals(
                new ServedPortion(A_FOOD_TYPE, A_QUANTITY, A_RECEIVED_QUANTITY),
                servedPortion);
    }

    @Test
    void whenServingAPortion_thenOtherKitchensAreNotUsed() {
        pantry.serve(new Portion(A_FOOD_TYPE, A_QUANTITY));

        verify(anotherKitchen, never()).sendFoodToOccupant(anyInt());
    }

    @Test
    void whenServingPortions_thenEachPortionIsServedByTheKitchenOfItsFoodType() {
        when(kitchen.sendFoodToOccupant(A_QUANTITY)).thenReturn(A_RECEIVED_QUANTITY);
        when(anotherKitchen.sendFoodToOccupant(A_QUANTITY)).thenReturn(A_QUANTITY);

        ServedMeal servedMeal = pantry.serveMeal(
                List.of(
                        new Portion(A_FOOD_TYPE, A_QUANTITY),
                        new Portion(ANOTHER_FOOD_TYPE, A_QUANTITY)));

        assertEquals(
                new ServedMeal(List.of(
                        new ServedPortion(A_FOOD_TYPE, A_QUANTITY, A_RECEIVED_QUANTITY),
                        new ServedPortion(ANOTHER_FOOD_TYPE, A_QUANTITY, A_QUANTITY))),
                servedMeal);
    }

    @Test
    void whenPrepare_thenKitchenStartsItsShiftWithItsAssignedCooks() {
        KitchenAssignment kitchenAssignment = new KitchenAssignment();
        kitchenAssignment.addCook(A_FOOD_TYPE, cook);
        kitchenAssignment.setDemand(A_FOOD_TYPE, A_QUANTITY);

        pantry.prepare(kitchenAssignment);

        verify(kitchen).startNewShift(A_QUANTITY, List.of(cook), null);
    }

    @Test
    void givenACopy_whenCancellingInTheCopy_thenTheOriginalSubscriptionStaysActive() {
        pantry.addSubscription(subscription);
        Pantry copy = pantry.copy();

        copy.cancelSubscription(A_SUBSCRIPTION_NAME);

        assertTrue(pantry.hasActiveSubscription(A_SUBSCRIPTION_NAME));
    }

    private void givenKitchen(Kitchen kitchen, int stockedQuantity, int expiringQuantity) {
        when(kitchen.getStockedQuantity()).thenReturn(stockedQuantity);
        when(kitchen.expiringQuantityAt(TONIGHT)).thenReturn(expiringQuantity);
    }
}
