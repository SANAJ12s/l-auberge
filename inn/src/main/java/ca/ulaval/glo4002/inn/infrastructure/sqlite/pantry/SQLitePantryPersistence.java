package ca.ulaval.glo4002.inn.infrastructure.sqlite.pantry;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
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
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteConnectionFactory;

public class SQLitePantryPersistence {

    private static final int PANTRY_ID = 1;

    private static final String SAVE_PANTRY_SQL = """
            INSERT INTO pantry (id)
            VALUES (?)
            ON CONFLICT(id) DO NOTHING
            """;

    private static final String SAVE_ORDER_SQL = """
            INSERT INTO processed_orders (
                food_type,
                quantity,
                ordered_at_night,
                delivery_night,
                pantry_id
            )
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String SELECT_ORDERS_SQL = """
            SELECT food_type, quantity, ordered_at_night, delivery_night
            FROM processed_orders
            WHERE pantry_id = ?
            ORDER BY id
            """;

    private static final String DELETE_ORDERS_SQL = """
            DELETE FROM processed_orders
            WHERE pantry_id = ?
            """;

    private static final String SELECT_SUBSCRIPTIONS_SQL = """
            SELECT name, food_type, quantity, period, status, refusal_reason, next_delivery_night
            FROM subscriptions
            WHERE pantry_id = ?
            ORDER BY id
            """;

    private static final String DELETE_SUBSCRIPTIONS_SQL = """
            DELETE FROM subscriptions
            WHERE pantry_id = ?
            """;

    private static final String SAVE_SUBSCRIPTION_SQL = """
            INSERT INTO subscriptions (
                pantry_id,
                name,
                food_type,
                quantity,
                period,
                status,
                refusal_reason,
                next_delivery_night
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_FOOD_RESERVES_SQL = """
            SELECT food_type,
                   max_capacity,
                   stocked_quantity,
                   total_discarded,
                   total_overflowed
            FROM food_reserves
            WHERE pantry_id = ?
            """;

    private static final String SELECT_SHIPMENTS_SQL = """
            SELECT quantity,
                   stocked_at_night,
                   discarded_at_night
            FROM shipments
            WHERE pantry_id = ?
              AND food_type = ?
            ORDER BY id
            """;

    private static final String SAVE_FOOD_RESERVE_SQL = """
            INSERT INTO food_reserves (
                pantry_id,
                food_type,
                max_capacity,
                stocked_quantity,
                total_discarded,
                total_overflowed
            )
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT(pantry_id, food_type) DO UPDATE SET
                max_capacity = excluded.max_capacity,
                stocked_quantity = excluded.stocked_quantity,
                total_discarded = excluded.total_discarded,
                total_overflowed = excluded.total_overflowed
            """;

    private static final String DELETE_SHIPMENTS_SQL = """
            DELETE FROM shipments
            WHERE pantry_id = ?
              AND food_type = ?
            """;

    private static final String SAVE_SHIPMENT_SQL = """
            INSERT INTO shipments (
                pantry_id,
                food_type,
                quantity,
                stocked_at_night,
                discarded_at_night
            )
            VALUES (?, ?, ?, ?, ?)
            """;

    private final SQLiteConnectionFactory connectionFactory;

    public SQLitePantryPersistence(SQLiteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public Pantry load() {
        Map<FoodType, FoodReserve> foodReserves = loadFoodReserves();
        List<ProcessedOrder> orders = loadOrders();
        List<Subscription> subscriptions = loadSubscriptions();

        if (foodReserves.isEmpty()) {
            Pantry defaultPantry = new Pantry();
            return new Pantry(defaultPantry.getFoodReserves(), orders, subscriptions);
        }
        return new Pantry(foodReserves, orders, subscriptions);
    }

    public void save(Pantry pantry) {
        savePantry();
        saveOrders(pantry.getOrders());
        saveSubscriptions(pantry.getSubscriptions());
        saveFoodReserves(pantry.getFoodReserves());
    }

    public void savePantry() {
        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(SAVE_PANTRY_SQL)) {

            statement.setInt(1, PANTRY_ID);
            statement.executeUpdate();

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save pantry in SQLite database", exception);
        }
    }

    public void saveOrders(List<ProcessedOrder> orders) {
        try (Connection connection = connectionFactory.openConnection()) {
            deleteOrders(connection);
            for (ProcessedOrder order : orders) {
                saveOrder(connection, order);
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save orders in SQLite database", exception);
        }
    }

    private List<ProcessedOrder> loadOrders() {
        List<ProcessedOrder> orders = new ArrayList<>();
        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(SELECT_ORDERS_SQL)) {

            statement.setInt(1, PANTRY_ID);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    FoodType foodType = FoodType.valueOf(resultSet.getString("food_type"));
                    int quantity = resultSet.getInt("quantity");
                    int orderedAtNight = resultSet.getInt("ordered_at_night");
                    int deliveryNight = resultSet.getInt("delivery_night");
                    orders.add(new ProcessedOrder(foodType, quantity, orderedAtNight, deliveryNight));
                }
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load orders from SQLite database", exception);
        }

        return orders;
    }

    private List<Subscription> loadSubscriptions() {
        List<Subscription> subscriptions = new ArrayList<>();

        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(SELECT_SUBSCRIPTIONS_SQL)) {

            statement.setInt(1, PANTRY_ID);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    String name = resultSet.getString("name");
                    FoodType foodType = FoodType.valueOf(resultSet.getString("food_type"));
                    int quantity = resultSet.getInt("quantity");
                    int period = resultSet.getInt("period");
                    SubscriptionStatus status = SubscriptionStatus.valueOf(resultSet.getString("status"));
                    String refusalReason = resultSet.getString("refusal_reason");
                    int deliveryNight = resultSet.getInt("next_delivery_night");
                    Integer nextDeliveryNight = resultSet.wasNull() ? null : deliveryNight;
                    subscriptions.add(new Subscription(name, foodType, quantity, period, status, refusalReason,
                            nextDeliveryNight));
                }
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load subscriptions from SQLite database", exception);
        }
        return subscriptions;
    }

    public void saveSubscriptions(List<Subscription> subscriptions) {
        try (Connection connection = connectionFactory.openConnection()) {
            deleteSubscriptions(connection);

            for (Subscription subscription : subscriptions) {
                saveSubscription(connection, subscription);
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save subscriptions in SQLite database", exception);
        }
    }

    private void deleteSubscriptions(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_SUBSCRIPTIONS_SQL)) {
            statement.setInt(1, PANTRY_ID);
            statement.executeUpdate();
        }
    }

    private void saveSubscription(
            Connection connection,
            Subscription subscription) throws SQLException {

        try (PreparedStatement statement = connection.prepareStatement(SAVE_SUBSCRIPTION_SQL)) {
            statement.setInt(1, PANTRY_ID);
            statement.setString(2, subscription.getName());
            statement.setString(3, subscription.getFoodType().toString());
            statement.setInt(4, subscription.getQuantity());
            statement.setInt(5, subscription.getPeriod());
            statement.setString(6, subscription.getStatus().toString());
            statement.setString(7, subscription.getRefusalReason());
            statement.setObject(8, subscription.getNextDeliveryNight());
            statement.executeUpdate();
        }
    }

    private void deleteOrders(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_ORDERS_SQL)) {
            statement.setInt(1, PANTRY_ID);
            statement.executeUpdate();
        }
    }

    private void saveOrder(Connection connection,
            ProcessedOrder processedOrder) throws SQLException {

        try (PreparedStatement statement = connection.prepareStatement(SAVE_ORDER_SQL)) {
            statement.setString(1, processedOrder.foodType().toString());
            statement.setInt(2, processedOrder.quantity());
            statement.setInt(3, processedOrder.orderedAtNight());
            statement.setInt(4, processedOrder.deliveryNight());
            statement.setInt(5, PANTRY_ID);
            statement.executeUpdate();
        }
    }

    private Map<FoodType, FoodReserve> loadFoodReserves() {
        Map<FoodType, FoodReserve> foodReserves = new EnumMap<>(FoodType.class);
        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(SELECT_FOOD_RESERVES_SQL)) {
            statement.setInt(1, PANTRY_ID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    FoodType foodType = FoodType.valueOf(resultSet.getString("food_type"));

                    int maxCapacity = resultSet.getInt("max_capacity");
                    int stockedQuantity = resultSet.getInt("stocked_quantity");
                    int totalDiscarded = resultSet.getInt("total_discarded");
                    int totalOverflowed = resultSet.getInt("total_overflowed");
                    List<Shipment> shipments = loadShipments(foodType);

                    FoodReserve foodReserve = new FoodReserve(foodType, maxCapacity, shipments, stockedQuantity,
                            totalDiscarded, totalOverflowed);
                    foodReserves.put(foodType, foodReserve);
                }
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load food reserves from SQLite database", exception);
        }

        return foodReserves;
    }

    private List<Shipment> loadShipments(FoodType foodType) {
        List<Shipment> shipments = new ArrayList<>();
        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(SELECT_SHIPMENTS_SQL)) {
            statement.setInt(1, PANTRY_ID);
            statement.setString(2, foodType.toString());
            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    int quantity = resultSet.getInt("quantity");
                    int stockedAtNight = resultSet.getInt("stocked_at_night");
                    int discardedAtNightValue = resultSet.getInt("discarded_at_night");
                    Integer discardedAtNight = resultSet.wasNull() ? null : discardedAtNightValue;
                    Shipment shipment = new Shipment(quantity, stockedAtNight, discardedAtNight);
                    shipments.add(shipment);
                }
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load shipments from SQLite database", exception);
        }
        return shipments;
    }

    public void saveFoodReserves(Map<FoodType, FoodReserve> foodReserves) {
        try (Connection connection = connectionFactory.openConnection()) {
            for (FoodReserve foodReserve : foodReserves.values()) {
                saveFoodReserve(connection, foodReserve);
                deleteShipments(connection, foodReserve.getFoodType());
                for (Shipment shipment : foodReserve.getShipments()) {
                    saveShipment(connection, foodReserve.getFoodType(), shipment);
                }
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save food reserves in SQLite database", exception);
        }
    }

    private void saveFoodReserve(
            Connection connection, FoodReserve foodReserve) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SAVE_FOOD_RESERVE_SQL)) {
            statement.setInt(1, PANTRY_ID);
            statement.setString(2, foodReserve.getFoodType().toString());
            statement.setInt(3, foodReserve.getMaxCapacity());
            statement.setInt(4, foodReserve.getStockedQuantity());
            statement.setInt(5, foodReserve.getTotalDiscarded());
            statement.setInt(6, foodReserve.getTotalOverflowed());
            statement.executeUpdate();
        }
    }

    private void deleteShipments(
            Connection connection, FoodType foodType) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_SHIPMENTS_SQL)) {
            statement.setInt(1, PANTRY_ID);
            statement.setString(2, foodType.toString());
            statement.executeUpdate();
        }
    }

    private void saveShipment(
            Connection connection, FoodType foodType, Shipment shipment) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SAVE_SHIPMENT_SQL)) {
            statement.setInt(1, PANTRY_ID);
            statement.setString(2, foodType.toString());
            statement.setInt(3, shipment.getQuantity());
            statement.setInt(4, shipment.getStockedAtNight());
            statement.setObject(5, shipment.getDiscardedAtNight());
            statement.executeUpdate();
        }
    }
}
