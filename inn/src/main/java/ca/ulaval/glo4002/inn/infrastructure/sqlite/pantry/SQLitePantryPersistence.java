package ca.ulaval.glo4002.inn.infrastructure.sqlite.pantry;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Shipment;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionRefusal;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionStatus;
import ca.ulaval.glo4002.inn.domain.pantry.kitchen.FoodReserve;
import ca.ulaval.glo4002.inn.domain.pantry.kitchen.FoodReserveShift;
import ca.ulaval.glo4002.inn.domain.pantry.kitchen.Kitchen;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;

public class SQLitePantryPersistence {

    private static final String SELECT_KITCHENS_SQL = """
            SELECT food_type
            FROM kitchens
            """;

    private static final String SELECT_FOOD_RESERVE_SQL = """
            SELECT max_capacity, stocked_quantity, total_discarded, total_overflowed,
                   stock_at_service_time
            FROM food_reserves
            WHERE food_type = ?
            """;

    private static final String SELECT_FOOD_RESERVE_SHIFT_SQL = """
            SELECT cooking_capacity, total_cooking_capacity, demand, freshness_keeper
            FROM food_reserve_shifts
            WHERE food_type = ?
            """;

    private static final String SELECT_COOKS_SQL = """
            SELECT cook_name
            FROM food_reserve_cooks
            WHERE food_type = ?
            ORDER BY position
            """;

    private static final String SELECT_SHIPMENTS_SQL = """
            SELECT quantity, stocked_at_night, discarded_at_night
            FROM shipments
            WHERE food_type = ?
            ORDER BY id
            """;

    private static final String SELECT_ORDERS_SQL = """
            SELECT food_type, quantity, ordered_at_night, delivery_night
            FROM processed_orders
            ORDER BY id
            """;

    private static final String SELECT_SUBSCRIPTIONS_SQL = """
            SELECT name, food_type, quantity, period, status, refusal_reason, next_delivery_night
            FROM subscriptions
            ORDER BY id
            """;
    private static final String DELETE_SHIPMENTS_SQL = "DELETE FROM shipments";
    private static final String DELETE_COOKS_SQL = "DELETE FROM food_reserve_cooks";
    private static final String DELETE_FOOD_RESERVE_SHIFTS_SQL = "DELETE FROM food_reserve_shifts";
    private static final String DELETE_FOOD_RESERVES_SQL = "DELETE FROM food_reserves";
    private static final String DELETE_KITCHENS_SQL = "DELETE FROM kitchens";
    private static final String DELETE_ORDERS_SQL = "DELETE FROM processed_orders";
    private static final String DELETE_SUBSCRIPTIONS_SQL = "DELETE FROM subscriptions";
    private static final String INSERT_KITCHEN_SQL = """
            INSERT INTO kitchens (food_type)
            VALUES (?)
            """;

    private static final String INSERT_FOOD_RESERVE_SQL = """
            INSERT INTO food_reserves (
                food_type, max_capacity, stocked_quantity, total_discarded,
                total_overflowed, stock_at_service_time
            )
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String INSERT_FOOD_RESERVE_SHIFT_SQL = """
            INSERT INTO food_reserve_shifts (
                food_type, cooking_capacity, total_cooking_capacity, demand, freshness_keeper
            )
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String INSERT_COOK_SQL = """
            INSERT INTO food_reserve_cooks (food_type, position, cook_name)
            VALUES (?, ?, ?)
            """;

    private static final String INSERT_SHIPMENT_SQL = """
            INSERT INTO shipments (food_type, quantity, stocked_at_night, discarded_at_night)
            VALUES (?, ?, ?, ?)
            """;

    private static final String INSERT_ORDER_SQL = """
            INSERT INTO processed_orders (food_type, quantity, ordered_at_night, delivery_night)
            VALUES (?, ?, ?, ?)
            """;

    private static final String INSERT_SUBSCRIPTION_SQL = """
            INSERT INTO subscriptions (name, food_type, quantity, period, status, refusal_reason, next_delivery_night)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

    private final SQLiteDatabase database;

    public SQLitePantryPersistence(SQLiteDatabase database) {
        this.database = database;
    }

    public Pantry load() {
        Map<FoodType, Kitchen> kitchens = new EnumMap<>(FoodType.class);

        for (Kitchen kitchen : database.query(SELECT_KITCHENS_SQL, this::readKitchen)) {
            kitchens.put(kitchen.getFoodType(), kitchen);
        }

        List<ProcessedOrder> orders = database.query(SELECT_ORDERS_SQL, this::readOrder);
        List<Subscription> subscriptions = database.query(SELECT_SUBSCRIPTIONS_SQL, this::readSubscription);

        return new Pantry(orders, subscriptions, kitchens);
    }

    public void save(Pantry pantry) {
        database.update(DELETE_SHIPMENTS_SQL);
        database.update(DELETE_COOKS_SQL);
        database.update(DELETE_FOOD_RESERVE_SHIFTS_SQL);
        database.update(DELETE_FOOD_RESERVES_SQL);
        database.update(DELETE_KITCHENS_SQL);
        database.update(DELETE_ORDERS_SQL);
        database.update(DELETE_SUBSCRIPTIONS_SQL);

        pantry.getKitchens().values().forEach(this::saveKitchen);
        pantry.getOrders().forEach(this::saveOrder);
        pantry.getSubscriptions().forEach(this::saveSubscription);
    }

    private Kitchen readKitchen(ResultSet resultSet) throws SQLException {
        FoodType foodType = FoodType.valueOf(resultSet.getString("food_type"));

        List<FoodReserve> foodReserves = database.query(
                SELECT_FOOD_RESERVE_SQL,
                rs -> readFoodReserve(rs, foodType),
                foodType);

        List<FoodReserveShift> shifts = database.query(
                SELECT_FOOD_RESERVE_SHIFT_SQL,
                rs -> readFoodReserveShift(rs, foodType),
                foodType);

        return new Kitchen(foodType, foodReserves.get(0), shifts.get(0));
    }

    private FoodReserve readFoodReserve(ResultSet resultSet, FoodType foodType) throws SQLException {
        List<Shipment> shipments = database.query(
                SELECT_SHIPMENTS_SQL,
                this::readShipment,
                foodType);

        return new FoodReserve(
                resultSet.getInt("max_capacity"),
                shipments,
                resultSet.getInt("stocked_quantity"),
                resultSet.getInt("total_discarded"),
                resultSet.getInt("total_overflowed"),
                resultSet.getInt("stock_at_service_time"));
    }

    private FoodReserveShift readFoodReserveShift(ResultSet resultSet, FoodType foodType)
            throws SQLException {
        List<String> cooks = database.query(
                SELECT_COOKS_SQL,
                this::readCookName,
                foodType);

        return new FoodReserveShift(
                resultSet.getInt("demand"),
                cooks,
                resultSet.getInt("cooking_capacity"),
                resultSet.getInt("total_cooking_capacity"),
                resultSet.getString("freshness_keeper"));
    }

    private String readCookName(ResultSet resultSet) throws SQLException {
        return resultSet.getString("cook_name");
    }

    private Shipment readShipment(ResultSet resultSet) throws SQLException {
        return new Shipment(resultSet.getInt("quantity"), resultSet.getInt("stocked_at_night"),
                SQLiteDatabase.nullableInt(resultSet, "discarded_at_night"));
    }

    private ProcessedOrder readOrder(ResultSet resultSet) throws SQLException {
        return new ProcessedOrder(FoodType.valueOf(resultSet.getString("food_type")), resultSet.getInt("quantity"),
                resultSet.getInt("ordered_at_night"), resultSet.getInt("delivery_night"));
    }

    private Subscription readSubscription(ResultSet resultSet) throws SQLException {
        return new Subscription(resultSet.getString("name"), FoodType.valueOf(resultSet.getString("food_type")),
                resultSet.getInt("quantity"), resultSet.getInt("period"),
                SubscriptionStatus.valueOf(resultSet.getString("status")),
                SQLiteDatabase.nullableEnum(resultSet, "refusal_reason", SubscriptionRefusal.class),
                SQLiteDatabase.nullableInt(resultSet, "next_delivery_night"));
    }

    private void saveKitchen(Kitchen kitchen) {
        FoodType foodType = kitchen.getFoodType();

        database.update(INSERT_KITCHEN_SQL, foodType);

        saveFoodReserve(foodType, kitchen.getFoodReserve());
        saveFoodReserveShift(foodType, kitchen.getFoodReserveShift());
    }

    private void saveFoodReserve(FoodType foodType, FoodReserve foodReserve) {
        database.update(
                INSERT_FOOD_RESERVE_SQL,
                foodType,
                foodReserve.getMaxFoodCapacity(),
                foodReserve.getStockedQuantity(),
                foodReserve.getTotalDiscarded(),
                foodReserve.getTotalOverflowed(),
                foodReserve.getStockAtServiceTime());

        for (Shipment shipment : foodReserve.getShipments()) {
            database.update(
                    INSERT_SHIPMENT_SQL,
                    foodType,
                    shipment.getQuantity(),
                    shipment.getStockedAtNight(),
                    shipment.getDiscardedAtNight());
        }
    }

    private void saveFoodReserveShift(FoodType foodType, FoodReserveShift shift) {
        database.update(
                INSERT_FOOD_RESERVE_SHIFT_SQL,
                foodType,
                shift.getCookingCapacity(),
                shift.getTotalCookingCapacity(),
                shift.getDemand(),
                shift.getFreshnessKeeper());

        List<String> cooks = shift.getCooks();

        for (int i = 0; i < cooks.size(); i++) {
            database.update(
                    INSERT_COOK_SQL,
                    foodType,
                    i,
                    cooks.get(i));
        }
    }

    private void saveOrder(ProcessedOrder order) {
        database.update(INSERT_ORDER_SQL, order.foodType(), order.quantity(), order.orderedAtNight(),
                order.deliveryNight());
    }

    private void saveSubscription(Subscription subscription) {
        database.update(INSERT_SUBSCRIPTION_SQL, subscription.getName(), subscription.getFoodType(),
                subscription.getQuantity(), subscription.getPeriod(), subscription.getStatus(),
                subscription.getRefusalReason(), subscription.getNextDeliveryNight());
    }
}
