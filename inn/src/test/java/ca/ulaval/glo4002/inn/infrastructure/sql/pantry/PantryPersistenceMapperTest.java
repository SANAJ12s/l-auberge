package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodReserve;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Shipment;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PantryPersistenceMapperTest {

    private static final String PLANT = FoodType.PLANT.name();
    private static final String MEAT = FoodType.MEAT.name();
    private static final int PLANT_MAX_CAPACITY = 40;
    private static final int PLANT_STOCKED_QUANTITY = 12;
    private static final int PLANT_TOTAL_DISCARDED = 5;
    private static final int PLANT_TOTAL_OVERFLOWED = 3;
    private static final int MEAT_MAX_CAPACITY = 30;
    private static final FoodReserveRow PLANT_RESERVE_ROW = new FoodReserveRow(PLANT, PLANT_MAX_CAPACITY,
            PLANT_STOCKED_QUANTITY, PLANT_TOTAL_DISCARDED, PLANT_TOTAL_OVERFLOWED);
    private static final FoodReserveRow MEAT_RESERVE_ROW = new FoodReserveRow(MEAT, MEAT_MAX_CAPACITY, 0, 0, 0);
    private static final List<FoodReserveRow> RESERVE_ROWS = List.of(PLANT_RESERVE_ROW, MEAT_RESERVE_ROW);
    private static final int A_STOCK_NIGHT = 1;
    private static final Integer A_DISCARD_NIGHT = 4;
    private static final int A_DISCARDED_QUANTITY = 12;
    private static final int A_STOCKED_QUANTITY = 10;
    private static final int A_MEAT_QUANTITY = 7;
    private static final ShipmentRow A_DISCARDED_PLANT_SHIPMENT_ROW = new ShipmentRow(PLANT, A_DISCARDED_QUANTITY,
            A_STOCK_NIGHT, A_DISCARD_NIGHT);
    private static final ShipmentRow A_STOCKED_PLANT_SHIPMENT_ROW = new ShipmentRow(PLANT, A_STOCKED_QUANTITY,
            A_STOCK_NIGHT, null);
    private static final ShipmentRow A_MEAT_SHIPMENT_ROW = new ShipmentRow(MEAT, A_MEAT_QUANTITY, A_STOCK_NIGHT, null);
    private static final Shipment A_DISCARDED_PLANT_SHIPMENT = new Shipment(A_DISCARDED_QUANTITY, A_STOCK_NIGHT,
            A_DISCARD_NIGHT);
    private static final Shipment A_STOCKED_PLANT_SHIPMENT = new Shipment(A_STOCKED_QUANTITY, A_STOCK_NIGHT, null);
    private static final Shipment A_MEAT_SHIPMENT = new Shipment(A_MEAT_QUANTITY, A_STOCK_NIGHT, null);
    private static final ProcessedOrderRow AN_ORDER_ROW = new ProcessedOrderRow(PLANT, 12, 3, 5);
    private static final ProcessedOrderRow A_LATER_ORDER_ROW = new ProcessedOrderRow(MEAT, 5, 4, 6);
    private static final ProcessedOrder AN_ORDER = new ProcessedOrder(FoodType.PLANT, 12, 3, 5);
    private static final ProcessedOrder A_LATER_ORDER = new ProcessedOrder(FoodType.MEAT, 5, 4, 6);
    private static final String A_SUBSCRIPTION_NAME = "Verger";
    private static final int A_QUANTITY = 5;
    private static final int A_PERIOD = 2;
    private static final Integer A_NEXT_DELIVERY_NIGHT = 7;
    private static final SubscriptionRow AN_ACTIVE_SUBSCRIPTION_ROW = new SubscriptionRow(A_SUBSCRIPTION_NAME, PLANT,
            A_QUANTITY, A_PERIOD, SubscriptionStatus.ACTIVE.name(), null, A_NEXT_DELIVERY_NIGHT);
    private static final SubscriptionRow A_REFUSED_SUBSCRIPTION_ROW = new SubscriptionRow(A_SUBSCRIPTION_NAME, PLANT,
            A_QUANTITY, A_PERIOD, SubscriptionStatus.REFUSED.name(), Subscription.NAME_ALREADY_USED, null);
    private static final Subscription AN_ACTIVE_SUBSCRIPTION = new Subscription(A_SUBSCRIPTION_NAME, FoodType.PLANT,
            A_QUANTITY, A_PERIOD, SubscriptionStatus.ACTIVE, null, A_NEXT_DELIVERY_NIGHT);
    private static final Subscription A_REFUSED_SUBSCRIPTION = new Subscription(A_SUBSCRIPTION_NAME, FoodType.PLANT,
            A_QUANTITY, A_PERIOD, SubscriptionStatus.REFUSED, Subscription.NAME_ALREADY_USED, null);
    private static final List<ShipmentRow> NO_SHIPMENT_ROWS = List.of();
    private static final List<ProcessedOrderRow> NO_ORDER_ROWS = List.of();
    private static final List<SubscriptionRow> NO_SUBSCRIPTION_ROWS = List.of();
    private static final List<Shipment> NO_SHIPMENTS = List.of();
    private static final List<ProcessedOrder> NO_ORDERS = List.of();
    private static final List<Subscription> NO_SUBSCRIPTIONS = List.of();

    private PantryPersistenceMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new PantryPersistenceMapper();
    }

    @Test
    void givenReserveRows_whenToDomain_thenEachReserveHasItsCapacityStockAndLosses() {
        Pantry pantry = mapper.toDomain(RESERVE_ROWS, NO_SHIPMENT_ROWS, NO_ORDER_ROWS, NO_SUBSCRIPTION_ROWS);

        FoodReserve plantReserve = pantry.getFoodReserves().get(FoodType.PLANT);
        assertEquals(Set.of(FoodType.PLANT, FoodType.MEAT), pantry.getFoodReserves().keySet());
        assertEquals(PLANT_MAX_CAPACITY, plantReserve.getMaxCapacity());
        assertEquals(PLANT_STOCKED_QUANTITY, plantReserve.getStockedQuantity());
        assertEquals(PLANT_TOTAL_DISCARDED, plantReserve.getTotalDiscarded());
        assertEquals(PLANT_TOTAL_OVERFLOWED, plantReserve.getTotalOverflowed());
    }

    @Test
    void givenShipmentRowsOfTwoReserves_whenToDomain_thenEachReserveGetsOnlyItsShipmentsInOrder() {
        List<ShipmentRow> shipmentRows = List.of(A_DISCARDED_PLANT_SHIPMENT_ROW, A_MEAT_SHIPMENT_ROW,
                A_STOCKED_PLANT_SHIPMENT_ROW);

        Pantry pantry = mapper.toDomain(RESERVE_ROWS, shipmentRows, NO_ORDER_ROWS, NO_SUBSCRIPTION_ROWS);

        assertEquals(List.of(A_DISCARDED_QUANTITY, A_STOCKED_QUANTITY), shipmentQuantitiesOf(pantry, FoodType.PLANT));
        assertEquals(List.of(A_MEAT_QUANTITY), shipmentQuantitiesOf(pantry, FoodType.MEAT));
    }

    @Test
    void givenShipmentRowWithNullDiscardedAtNight_whenToDomain_thenShipmentIsStillInStock() {
        Pantry pantry = mapper.toDomain(RESERVE_ROWS, List.of(A_STOCKED_PLANT_SHIPMENT_ROW), NO_ORDER_ROWS,
                NO_SUBSCRIPTION_ROWS);

        assertTrue(firstShipmentOf(pantry, FoodType.PLANT).isInStock());
    }

    @Test
    void givenDiscardedShipmentRow_whenToDomain_thenShipmentKeepsItsDiscardedNight() {
        Pantry pantry = mapper.toDomain(RESERVE_ROWS, List.of(A_DISCARDED_PLANT_SHIPMENT_ROW), NO_ORDER_ROWS,
                NO_SUBSCRIPTION_ROWS);

        assertEquals(A_DISCARD_NIGHT, firstShipmentOf(pantry, FoodType.PLANT).getDiscardedAtNight());
    }

    @Test
    void givenOrderRows_whenToDomain_thenEachOrderIsRebuilt() {
        Pantry pantry = mapper.toDomain(RESERVE_ROWS, NO_SHIPMENT_ROWS, List.of(AN_ORDER_ROW, A_LATER_ORDER_ROW),
                NO_SUBSCRIPTION_ROWS);

        assertEquals(List.of(AN_ORDER, A_LATER_ORDER), pantry.getOrders());
    }

    @Test
    void givenActiveSubscriptionRow_whenToDomain_thenSubscriptionKeepsItsFieldsAndNextDelivery() {
        Pantry pantry = mapper.toDomain(RESERVE_ROWS, NO_SHIPMENT_ROWS, NO_ORDER_ROWS,
                List.of(AN_ACTIVE_SUBSCRIPTION_ROW));

        Subscription subscription = pantry.getSubscriptions().getFirst();
        assertEquals(A_SUBSCRIPTION_NAME, subscription.getName());
        assertEquals(FoodType.PLANT, subscription.getFoodType());
        assertEquals(A_QUANTITY, subscription.getQuantity());
        assertEquals(A_PERIOD, subscription.getPeriod());
        assertEquals(A_NEXT_DELIVERY_NIGHT, subscription.getNextDeliveryNight());
    }

    @Test
    void givenRefusedSubscriptionRow_whenToDomain_thenSubscriptionKeepsStatusReasonAndNullNextDelivery() {
        Pantry pantry = mapper.toDomain(RESERVE_ROWS, NO_SHIPMENT_ROWS, NO_ORDER_ROWS,
                List.of(A_REFUSED_SUBSCRIPTION_ROW));

        Subscription subscription = pantry.getSubscriptions().getFirst();
        assertEquals(SubscriptionStatus.REFUSED, subscription.getStatus());
        assertEquals(Subscription.NAME_ALREADY_USED, subscription.getRefusalReason());
        assertNull(subscription.getNextDeliveryNight());
    }

    @Test
    void givenPantry_whenToFoodReserveRows_thenReturnsOneRowPerReserve() {
        Pantry pantry = aPantry(NO_SHIPMENTS, NO_SHIPMENTS, NO_ORDERS, NO_SUBSCRIPTIONS);

        List<FoodReserveRow> rows = mapper.toFoodReserveRows(pantry);

        assertEquals(RESERVE_ROWS, rows);
    }

    @Test
    void givenPantryWithShipments_whenToShipmentRows_thenReturnsOneRowPerShipmentWithItsFoodType() {
        Pantry pantry = aPantry(List.of(A_DISCARDED_PLANT_SHIPMENT, A_STOCKED_PLANT_SHIPMENT), List.of(A_MEAT_SHIPMENT),
                NO_ORDERS, NO_SUBSCRIPTIONS);

        List<ShipmentRow> rows = mapper.toShipmentRows(pantry);

        assertEquals(List.of(A_DISCARDED_PLANT_SHIPMENT_ROW, A_STOCKED_PLANT_SHIPMENT_ROW, A_MEAT_SHIPMENT_ROW), rows);
    }

    @Test
    void givenPantryWithOrders_whenToProcessedOrderRows_thenReturnsOneRowPerOrder() {
        Pantry pantry = aPantry(NO_SHIPMENTS, NO_SHIPMENTS, List.of(AN_ORDER, A_LATER_ORDER), NO_SUBSCRIPTIONS);

        List<ProcessedOrderRow> rows = mapper.toProcessedOrderRows(pantry);

        assertEquals(List.of(AN_ORDER_ROW, A_LATER_ORDER_ROW), rows);
    }

    @Test
    void givenPantryWithSubscriptions_whenToSubscriptionRows_thenReturnsOneRowPerSubscription() {
        Pantry pantry = aPantry(NO_SHIPMENTS, NO_SHIPMENTS, NO_ORDERS,
                List.of(AN_ACTIVE_SUBSCRIPTION, A_REFUSED_SUBSCRIPTION));

        List<SubscriptionRow> rows = mapper.toSubscriptionRows(pantry);

        assertEquals(List.of(AN_ACTIVE_SUBSCRIPTION_ROW, A_REFUSED_SUBSCRIPTION_ROW), rows);
    }

    private static List<Integer> shipmentQuantitiesOf(Pantry pantry, FoodType foodType) {
        return pantry.getFoodReserves().get(foodType).getShipments().stream().map(Shipment::getQuantity).toList();
    }

    private static Shipment firstShipmentOf(Pantry pantry, FoodType foodType) {
        return pantry.getFoodReserves().get(foodType).getShipments().getFirst();
    }

    private static Pantry aPantry(List<Shipment> plantShipments, List<Shipment> meatShipments,
            List<ProcessedOrder> orders, List<Subscription> subscriptions) {
        FoodReserve plantReserve = new FoodReserve(FoodType.PLANT, PLANT_MAX_CAPACITY, plantShipments,
                PLANT_STOCKED_QUANTITY, PLANT_TOTAL_DISCARDED, PLANT_TOTAL_OVERFLOWED);
        FoodReserve meatReserve = new FoodReserve(FoodType.MEAT, MEAT_MAX_CAPACITY, meatShipments, 0, 0, 0);
        return new Pantry(Map.of(FoodType.PLANT, plantReserve, FoodType.MEAT, meatReserve), orders, subscriptions);
    }
}
