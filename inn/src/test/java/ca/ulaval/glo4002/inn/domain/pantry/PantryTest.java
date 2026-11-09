package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Serving;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PantryTest {

    private static final FoodType A_FOOD_TYPE = FoodType.MEAT;
    private static final FoodType ANOTHER_FOOD_TYPE = FoodType.PLANT;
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

    private static final ExistenceNumber AN_EXISTANCE_NUMBER = new ExistenceNumber("EX-4417-Q");
    private static final Serving A_SERVING = new Serving(AN_EXISTANCE_NUMBER, A_FOOD_TYPE, A_QUANTITY,
            A_RECEIVED_QUANTITY);

    private static final int TONIGHT = 4;
    private static final int AN_EXPIRING_STOCK = 10;
    private static final int A_FRESH_STOCK_AS_LARGE = AN_EXPIRING_STOCK;
    private static final int A_LARGER_FRESH_STOCK = 30;
    private static final int NO_STOCK = 0;
    private static final int NOTHING_EXPIRING = 0;
    private Subscription aSubscription;

    @Mock
    private FoodReserve aFoodReserve;
    @Mock
    private FoodReserve anotherFoodReserve;
    private Pantry pantry;

    @BeforeEach
    void setUp() {
        pantry = new Pantry(new EnumMap<>(Map.of(A_FOOD_TYPE, aFoodReserve, ANOTHER_FOOD_TYPE, anotherFoodReserve)),
                EMPTY_ORDER_LIST, EMPTY_SUBSCRIPTION_LIST);
        aSubscription = new Subscription(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY,
                A_PERIOD, AN_EXECUTION_NIGHT);
    }

    @Test
    void whenOrderIsPlaced_thenOrderIsSaved() {
        pantry.addOrder(PROCESSED_ORDER);

        assertEquals(PROCESSED_ORDER, pantry.getOrders().getFirst());
    }

    @Test
    void givenInvalidFoodType_whenOrderIsPlaced_thenOrderIsIgnored() {
        pantry.addOrder(new ProcessedOrder(FoodType.INVALID, A_QUANTITY, A_NIGHT_ORDERED, A_DELIVERY_NIGHT));

        assertTrue(pantry.getOrders().isEmpty());
    }

    @Test
    void givenZeroQuantity_whenOrderIsPlaced_thenOrderIsIgnored() {
        pantry.addOrder(new ProcessedOrder(A_FOOD_TYPE, A_ZERO_QUANTITY, A_NIGHT_ORDERED, A_DELIVERY_NIGHT));

        assertTrue(pantry.getOrders().isEmpty());
    }

    @Test
    void givenDeliveryBeforeTheOrder_whenOrderIsPlaced_thenOrderIsIgnored() {
        pantry.addOrder(new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY, A_NIGHT_ORDERED, A_NIGHT_ORDERED - 1));

        assertTrue(pantry.getOrders().isEmpty());
    }

    @Test
    void givenOrdersWithDifferentDeliveryNights_whenGettingOrders_thenOrdersAreSortedByDeliveryNight() {
        pantry.addOrder(AN_ORDER_FOR_THE_NIGHT_AFTER);
        pantry.addOrder(AN_ORDER_FOR_A_NIGHT);

        assertEquals(List.of(AN_ORDER_FOR_A_NIGHT, AN_ORDER_FOR_THE_NIGHT_AFTER), pantry.getOrders());
    }

    @Test
    void givenOrdersWithSameDeliveryNight_whenGettingOrders_thenOrdersKeepTheirExecutionOrder() {
        pantry.addOrder(AN_ORDER_FOR_A_NIGHT);
        pantry.addOrder(ANOTHER_ORDER_FOR_THE_SAME_NIGHT);

        assertEquals(List.of(AN_ORDER_FOR_A_NIGHT, ANOTHER_ORDER_FOR_THE_SAME_NIGHT), pantry.getOrders());
    }

    @Test
    void whenPantryIsCreated_thenItHasAReserveForEachFoodTypeInOrder() {
        Pantry defaultPantry = new Pantry();

        Map<FoodType, FoodReserve> reserves = defaultPantry.getFoodReserves();

        assertEquals(List.of(FoodType.PLANT, FoodType.MEAT, FoodType.MINERAL), List.copyOf(reserves.keySet()));
    }

    @Test
    void whenPantryIsCreated_thenReservesHaveTheirMaxCapacity() {
        Pantry defaultPantry = new Pantry();

        assertEquals(PLANT_MAX_CAPACITY, defaultPantry.getFoodReserves().get(FoodType.PLANT).getMaxCapacity());
        assertEquals(MEAT_MAX_CAPACITY, defaultPantry.getFoodReserves().get(FoodType.MEAT).getMaxCapacity());
        assertEquals(MINERAL_MAX_CAPACITY, defaultPantry.getFoodReserves().get(FoodType.MINERAL).getMaxCapacity());
    }

    @Test
    void givenDeliveryNight_whenStockingDeliveries_thenOrderIsStockedInTheReserveOfItsFoodType() {
        pantry.addOrder(PROCESSED_ORDER);

        pantry.stockDeliveries(PROCESSED_ORDER.deliveryNight());

        verify(aFoodReserve).stock(PROCESSED_ORDER.quantity(), PROCESSED_ORDER.deliveryNight());
        verify(anotherFoodReserve, never()).stock(anyInt(), anyInt());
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

        verify(aFoodReserve, never()).stock(anyInt(), anyInt());
    }

    @Test
    void whenSubscriptionIsAdded_thenSubscriptionIsSaved() {
        pantry.addSubscription(aSubscription);

        assertEquals(List.of(aSubscription), pantry.getSubscriptions());
    }

    @Test
    void givenInvalidFoodType_whenSubscriptionIsAdded_thenSubscriptionIsIgnored() {
        pantry.addSubscription(new Subscription(A_SUBSCRIPTION_NAME, FoodType.INVALID, A_QUANTITY, A_PERIOD,
                AN_EXECUTION_NIGHT));

        assertTrue(pantry.getSubscriptions().isEmpty());
    }

    @Test
    void givenZeroQuantity_whenSubscriptionIsAdded_thenSubscriptionIsIgnored() {
        pantry.addSubscription(new Subscription(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_ZERO_QUANTITY, A_PERIOD,
                AN_EXECUTION_NIGHT));

        assertTrue(pantry.getSubscriptions().isEmpty());
    }

    @Test
    void givenZeroPeriod_whenSubscriptionIsAdded_thenSubscriptionIsIgnored() {
        pantry.addSubscription(new Subscription(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_ZERO_PERIOD,
                AN_EXECUTION_NIGHT));

        assertTrue(pantry.getSubscriptions().isEmpty());
    }

    @Test
    void givenNameAlreadyActive_whenSubscriptionIsAdded_thenSubscriptionIsRefused() {
        Subscription sameNameSubscription = new Subscription(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD,
                AN_EXECUTION_NIGHT);
        pantry.addSubscription(aSubscription);

        pantry.addSubscription(sameNameSubscription);

        assertEquals(SubscriptionStatus.REFUSED, sameNameSubscription.getStatus());
    }

    @Test
    void givenNameAlreadyActive_whenSubscriptionIsAdded_thenRefusalReasonIsNameAlreadyUsed() {
        Subscription sameNameSubscription = new Subscription(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD,
                AN_EXECUTION_NIGHT);
        pantry.addSubscription(aSubscription);

        pantry.addSubscription(sameNameSubscription);

        assertEquals(Subscription.NAME_ALREADY_USED, sameNameSubscription.getRefusalReason());
    }

    @Test
    void givenActiveSubscription_whenCancellingSubscription_thenSubscriptionIsCancelled() {
        pantry.addSubscription(aSubscription);

        pantry.cancelSubscription(A_SUBSCRIPTION_NAME);

        assertEquals(SubscriptionStatus.CANCELLED, aSubscription.getStatus());
    }

    @Test
    void givenNoSubscriptionWithThatName_whenCancellingSubscription_thenNothingIsCancelled() {
        pantry.addSubscription(aSubscription);

        pantry.cancelSubscription(AN_UNKNOWN_SUBSCRIPTION_NAME);

        assertEquals(SubscriptionStatus.ACTIVE, aSubscription.getStatus());
    }

    @Test
    void givenCancelledSubscription_whenCancellingSubscription_thenSubscriptionStaysCancelled() {
        pantry.addSubscription(aSubscription);
        aSubscription.cancel();

        pantry.cancelSubscription(A_SUBSCRIPTION_NAME);

        assertEquals(SubscriptionStatus.CANCELLED, aSubscription.getStatus());
        assertNull(aSubscription.getNextDeliveryNight());
    }

    @Test
    void givenSubscriptionDueTonight_whenStockingDeliveries_thenItIsNoLongerDueTonight() {
        pantry.addSubscription(aSubscription);

        pantry.stockDeliveries(A_SUBSCRIPTION_DELIVERY_NIGHT);

        assertFalse(aSubscription.isDueAt(A_SUBSCRIPTION_DELIVERY_NIGHT));
    }

    @Test
    void givenCancelledSubscription_whenStockingDeliveriesOnItsDeliveryNight_thenNothingIsStocked() {
        pantry.addSubscription(aSubscription);
        aSubscription.cancel();

        pantry.stockDeliveries(A_SUBSCRIPTION_DELIVERY_NIGHT);

        verify(aFoodReserve, never()).stock(anyInt(), anyInt());
    }

    @Test
    void givenActiveSubscription_whenCheckingIfNameIsUsed_thenNameIsUsed() {
        pantry.addSubscription(aSubscription);

        assertTrue(pantry.hasActiveSubscription(A_SUBSCRIPTION_NAME));
    }

    @Test
    void givenCancelledSubscription_whenCheckingIfNameIsUsed_thenNameIsFree() {
        pantry.addSubscription(aSubscription);
        aSubscription.cancel();

        assertFalse(pantry.hasActiveSubscription(A_SUBSCRIPTION_NAME));
    }

    @Test
    void givenRenewedSubscriptionName_whenCancellingSubscription_thenActiveSubscriptionIsCancelled() {
        Subscription renewedSubscription = new Subscription(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY, A_PERIOD,
                AN_EXECUTION_NIGHT);
        pantry.addSubscription(aSubscription);
        aSubscription.cancel();
        pantry.addSubscription(renewedSubscription);

        pantry.cancelSubscription(A_SUBSCRIPTION_NAME);

        assertEquals(SubscriptionStatus.CANCELLED, renewedSubscription.getStatus());
    }

    @Test
    void givenRefusedSubscription_whenCancellingSubscription_thenSubscriptionStaysRefused() {
        pantry.addSubscription(aSubscription);
        aSubscription.refuse(Subscription.NAME_ALREADY_USED);

        pantry.cancelSubscription(A_SUBSCRIPTION_NAME);

        assertEquals(SubscriptionStatus.REFUSED, aSubscription.getStatus());
    }

    @Test
    void whenDiscardingExpired_thenEveryReserveDiscardsItsExpiredFood() {
        pantry.discardExpired(A_DELIVERY_NIGHT);

        verify(aFoodReserve).discardExpired(A_DELIVERY_NIGHT);
        verify(anotherFoodReserve).discardExpired(A_DELIVERY_NIGHT);
    }

    @Test
    void givenHalfOfTheStockExpiring_whenHalfOrMoreExpires_thenTrue() {
        givenReserve(aFoodReserve, AN_EXPIRING_STOCK, AN_EXPIRING_STOCK);
        givenReserve(anotherFoodReserve, A_FRESH_STOCK_AS_LARGE, NOTHING_EXPIRING);

        boolean halfOrMoreExpires = pantry.halfOrMoreExpires(TONIGHT);

        assertTrue(halfOrMoreExpires);
    }

    @Test
    void givenLessThanHalfOfAllReservesExpiring_whenHalfOrMoreExpires_thenFalse() {
        givenReserve(aFoodReserve, AN_EXPIRING_STOCK, AN_EXPIRING_STOCK);
        givenReserve(anotherFoodReserve, A_LARGER_FRESH_STOCK, NOTHING_EXPIRING);

        boolean halfOrMoreExpires = pantry.halfOrMoreExpires(TONIGHT);

        assertFalse(halfOrMoreExpires);
    }

    @Test
    void givenAnEmptyPantry_whenHalfOrMoreExpires_thenFalse() {
        givenReserve(aFoodReserve, NO_STOCK, NOTHING_EXPIRING);
        givenReserve(anotherFoodReserve, NO_STOCK, NOTHING_EXPIRING);

        boolean halfOrMoreExpires = pantry.halfOrMoreExpires(TONIGHT);

        assertFalse(halfOrMoreExpires);
    }

    @Test
    void whenSendingFoodToOccupant_thenReturnsQuantitySentByTheReserveOfThatFoodType() {
        when(aFoodReserve.sendFoodToOccupant(A_QUANTITY)).thenReturn(A_RECEIVED_QUANTITY);

        int receivedQuantity = pantry.sendFoodToOccupant(A_FOOD_TYPE, A_QUANTITY);

        assertEquals(A_RECEIVED_QUANTITY, receivedQuantity);
    }

    @Test
    void whenSendingFoodToOccupant_thenOtherReservesAreNotUsed() {
        pantry.sendFoodToOccupant(A_FOOD_TYPE, A_QUANTITY);

        verify(anotherFoodReserve, never()).sendFoodToOccupant(anyInt());
    }

    @Test
    void givenServingAdded_whenTakingServingSnapshot_thenSnapshotContainsServing() {
        pantry.addServings(A_SERVING);
        Servings snapshot = new Servings();

        pantry.addServingSnapshot(snapshot);

        assertTrue(snapshot.getAllServings().contains(A_SERVING));
    }

    @Test
    void givenServingAdded_whenClearingServings_thenSnapshotIsEmpty() {
        pantry.addServings(A_SERVING);
        pantry.clearServings();
        Servings snapshot = new Servings();

        pantry.addServingSnapshot(snapshot);

        assertTrue(snapshot.getAllServings().isEmpty());
    }

    @Test
    void givenNoServing_whenTakingServingSnapshot_thenSnapshotIsEmpty() {
        Servings snapshot = new Servings();

        pantry.addServingSnapshot(snapshot);

        assertTrue(snapshot.getAllServings().isEmpty());
    }

    private void givenReserve(FoodReserve reserve, int stockedQuantity, int expiringQuantity) {
        when(reserve.getStockedQuantity()).thenReturn(stockedQuantity);
        when(reserve.expiringQuantityAt(TONIGHT)).thenReturn(expiringQuantity);
    }
}
