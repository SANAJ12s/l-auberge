package ca.ulaval.glo4002.inn.infrastructure.sqlite.actions;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.PlaceOrderAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.SubscribeAction;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;

public class SQLiteFoodActionsPersistence {

    private static final String SELECT_ORDER_PLACEMENTS_SQL = """
            SELECT position, food_type, quantity, delivery_delay
            FROM pending_order_placements
            """;
    private static final String SELECT_SUBSCRIPTIONS_SQL = """
            SELECT position, subscription_name, food_type, quantity, period
            FROM pending_subscriptions
            """;
    private static final String SELECT_SUBSCRIPTION_CANCELLATIONS_SQL = """
            SELECT position, subscription_name
            FROM pending_subscription_cancellations
            """;
    private static final String DELETE_ORDER_PLACEMENTS_SQL = "DELETE FROM pending_order_placements";
    private static final String DELETE_SUBSCRIPTIONS_SQL = "DELETE FROM pending_subscriptions";
    private static final String DELETE_SUBSCRIPTION_CANCELLATIONS_SQL = "DELETE FROM pending_subscription_cancellations";
    private static final String INSERT_ORDER_PLACEMENT_SQL = """
            INSERT INTO pending_order_placements (position, food_type, quantity, delivery_delay)
            VALUES (?, ?, ?, ?)
            """;
    private static final String INSERT_SUBSCRIPTION_SQL = """
            INSERT INTO pending_subscriptions (position, subscription_name, food_type, quantity, period)
            VALUES (?, ?, ?, ?, ?)
            """;
    private static final String INSERT_SUBSCRIPTION_CANCELLATION_SQL = """
            INSERT INTO pending_subscription_cancellations (position, subscription_name)
            VALUES (?, ?)
            """;

    private final SQLiteDatabase database;

    public SQLiteFoodActionsPersistence(SQLiteDatabase database) {
        this.database = database;
    }

    public List<Action> load() {
        return Stream.of(
                database.query(SELECT_ORDER_PLACEMENTS_SQL, this::readPlaceOrder),
                database.query(SELECT_SUBSCRIPTIONS_SQL, this::readSubscribe),
                database.query(SELECT_SUBSCRIPTION_CANCELLATIONS_SQL, this::readCancelSubscription))
                .flatMap(List::stream)
                .sorted(Map.Entry.comparingByKey())
                .map(Map.Entry::getValue)
                .toList();
    }

    public void save(List<Action> actions) {
        database.update(DELETE_ORDER_PLACEMENTS_SQL);
        database.update(DELETE_SUBSCRIPTIONS_SQL);
        database.update(DELETE_SUBSCRIPTION_CANCELLATIONS_SQL);
        for (int position = 0; position < actions.size(); position++) {
            save(position, actions.get(position));
        }
    }

    private Map.Entry<Integer, Action> readPlaceOrder(ResultSet resultSet) throws SQLException {
        return Map.entry(resultSet.getInt("position"), new PlaceOrderAction(
                FoodType.valueOf(resultSet.getString("food_type")),
                resultSet.getInt("quantity"),
                resultSet.getInt("delivery_delay")));
    }

    private Map.Entry<Integer, Action> readSubscribe(ResultSet resultSet) throws SQLException {
        return Map.entry(resultSet.getInt("position"), new SubscribeAction(
                resultSet.getString("subscription_name"),
                FoodType.valueOf(resultSet.getString("food_type")),
                resultSet.getInt("quantity"),
                resultSet.getInt("period")));
    }

    private Map.Entry<Integer, Action> readCancelSubscription(ResultSet resultSet) throws SQLException {
        return Map.entry(resultSet.getInt("position"),
                new CancelSubscriptionAction(resultSet.getString("subscription_name")));
    }

    private void save(int position, Action action) {
        switch (action) {
            case PlaceOrderAction(FoodType foodType, int quantity, int deliveryDelay) -> {
                database.update(INSERT_ORDER_PLACEMENT_SQL, position, foodType, quantity, deliveryDelay);
            }
            case SubscribeAction(String subscriptionName, FoodType foodType, int quantity, int period) -> {
                database.update(INSERT_SUBSCRIPTION_SQL, position, subscriptionName, foodType, quantity, period);
            }
            case CancelSubscriptionAction(String subscriptionName) -> {
                database.update(INSERT_SUBSCRIPTION_CANCELLATION_SQL, position, subscriptionName);
            }
            default -> throw new IllegalStateException("Unsupported food action: " + action.getClass().getSimpleName());
        }
    }
}
