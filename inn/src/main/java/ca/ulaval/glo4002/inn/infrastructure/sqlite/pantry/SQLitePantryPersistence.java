package ca.ulaval.glo4002.inn.infrastructure.sqlite.pantry;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.pantry.FoodReserve;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Shipment;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionStatus;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;

public class SQLitePantryPersistence {

    private static final String SELECT_FOOD_RESERVES_SQL = """
            SELECT food_type, max_capacity, stocked_quantity, total_discarded, total_overflowed
            FROM food_reserves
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
    private static final String DELETE_FOOD_RESERVES_SQL = "DELETE FROM food_reserves";
    private static final String DELETE_ORDERS_SQL = "DELETE FROM processed_orders";
    private static final String DELETE_SUBSCRIPTIONS_SQL = "DELETE FROM subscriptions";
    private static final String INSERT_FOOD_RESERVE_SQL = """
            INSERT INTO food_reserves (food_type, max_capacity, stocked_quantity, total_discarded, total_overflowed)
            VALUES (?, ?, ?, ?, ?)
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
        Map<FoodType, FoodReserve> foodReserves = new EnumMap<>(FoodType.class);
        for (FoodReserve foodReserve : database.query(SELECT_FOOD_RESERVES_SQL, this::readFoodReserve)) {
            foodReserves.put(foodReserve.getFoodType(), foodReserve);
        }
        List<ProcessedOrder> orders = database.query(SELECT_ORDERS_SQL, this::readOrder);
        List<Subscription> subscriptions = database.query(SELECT_SUBSCRIPTIONS_SQL, this::readSubscription);
        return new Pantry(foodReserves, orders, subscriptions);
    }

    public void save(Pantry pantry) {
        database.update(DELETE_SHIPMENTS_SQL);
        database.update(DELETE_FOOD_RESERVES_SQL);
        database.update(DELETE_ORDERS_SQL);
        database.update(DELETE_SUBSCRIPTIONS_SQL);
        pantry.getFoodReserves().values().forEach(this::saveFoodReserve);
        pantry.getOrders().forEach(this::saveOrder);
        pantry.getSubscriptions().forEach(this::saveSubscription);
    }

    private FoodReserve readFoodReserve(ResultSet resultSet) throws SQLException {
        FoodType foodType = FoodType.valueOf(resultSet.getString("food_type"));
        List<Shipment> shipments = database.query(SELECT_SHIPMENTS_SQL, this::readShipment, foodType);
        return new FoodReserve(foodType, resultSet.getInt("max_capacity"), shipments,
                resultSet.getInt("stocked_quantity"), resultSet.getInt("total_discarded"),
                resultSet.getInt("total_overflowed"));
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
                SubscriptionStatus.valueOf(resultSet.getString("status")), resultSet.getString("refusal_reason"),
                SQLiteDatabase.nullableInt(resultSet, "next_delivery_night"));
    }

    private void saveFoodReserve(FoodReserve foodReserve) {
        database.update(INSERT_FOOD_RESERVE_SQL, foodReserve.getFoodType(), foodReserve.getMaxCapacity(),
                foodReserve.getStockedQuantity(), foodReserve.getTotalDiscarded(), foodReserve.getTotalOverflowed());
        for (Shipment shipment : foodReserve.getShipments()) {
            database.update(INSERT_SHIPMENT_SQL, foodReserve.getFoodType(), shipment.getQuantity(),
                    shipment.getStockedAtNight(), shipment.getDiscardedAtNight());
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
