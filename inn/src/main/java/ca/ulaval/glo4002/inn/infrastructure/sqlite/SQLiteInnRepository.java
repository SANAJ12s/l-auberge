package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummarySnapshotter;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

public class SQLiteInnRepository implements InnRepository {

    private static final int INN_ID = 1;
    private static final int PANTRY_ID = 1;

    private static final String SELECT_CURRENT_NIGHT_SQL = "SELECT current_night FROM inn WHERE id = ?";

    private static final String SAVE_CURRENT_NIGHT_SQL = """
            INSERT INTO inn (id, current_night, pantry_id)
            VALUES (?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET current_night = excluded.current_night
            """;
    private static final String SAVE_PANTRY = """
            INSERT INTO pantry (id)
            VALUES (?)
            ON CONFLICT(id) DO NOTHING
            """;
    private static final String SAVE_ORDER_SQL = """
            INSERT INTO processed_orders (food_type, quantity, ordered_at_night, delivery_night, pantry_id)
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

    private final SQLiteConnectionFactory connectionFactory;
    private Inn inn;

    public SQLiteInnRepository(Path databasePath) {
        this(new SQLiteConnectionFactory(databasePath));
    }

    public SQLiteInnRepository(SQLiteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
        SQLiteDatabaseInitializer databaseInitializer = new SQLiteDatabaseInitializer(connectionFactory);
        databaseInitializer.initialize();
        inn = loadInn();
    }

    @Override
    public Inn getInn() {
        return inn;
    }

    @Override
    public void save(Inn inn) {
        savePantry();
        saveOrders(inn.getOrders());
        saveCurrentNight(inn.getCurrentNight());
        this.inn = inn;
    }

    private Inn loadInn() {
        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(SELECT_CURRENT_NIGHT_SQL)) {
            statement.setInt(1, INN_ID);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    int currentNight = resultSet.getInt("current_night");
                    return new Inn(currentNight, loadPantry(), new Rooms(), new RejectedRooms(), new Travellers(),
                            new LastNightSummarySnapshotter(loadPantry(), new Departures(), currentNight));
                    // TODO: get room list
                    // TODO: get traveller list
                    // TODO: get subscriptions
                }
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load inn from SQLite database", exception);
        }

        Inn newInn = new Inn();
        save(newInn);
        return newInn;
    }

    private Pantry loadPantry() {
        Pantry pantry = new Pantry();

        List<ProcessedOrder> orders = loadOrders();

        for (ProcessedOrder order : orders) {
            pantry.addOrder(order);
        }
        return pantry;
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

                    ProcessedOrder order = new ProcessedOrder(foodType, quantity, orderedAtNight, deliveryNight);

                    orders.add(order);
                }
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load orders from SQLite database", exception);
        }

        return orders;
    }

    private void saveCurrentNight(int currentNight) {
        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(SAVE_CURRENT_NIGHT_SQL)) {
            statement.setInt(1, INN_ID);
            statement.setInt(2, currentNight);
            statement.setInt(3, PANTRY_ID);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save inn in SQLite database", exception);
        }
    }

    private void savePantry() {
        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(SAVE_PANTRY)) {
            statement.setInt(1, PANTRY_ID);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save pantry in SQLite database", exception);
        }
    }

    public void saveOrders(List<ProcessedOrder> orders) {
        try (Connection connection = connectionFactory.openConnection()) {
            deleteOrders(connection);
            for (ProcessedOrder processedOrder : orders) {
                saveOrder(connection, processedOrder);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save orders in SQLite database", exception);
        }
    }

    private void deleteOrders(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_ORDERS_SQL)) {
            statement.setInt(1, PANTRY_ID);
            statement.executeUpdate();
        }
    }

    private void saveOrder(Connection connection, ProcessedOrder processedOrder) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SAVE_ORDER_SQL)) {
            statement.setString(1, processedOrder.foodType().toString());
            statement.setInt(2, processedOrder.quantity());
            statement.setInt(3, processedOrder.orderedAtNight());
            statement.setInt(4, processedOrder.deliveryNight());
            statement.setInt(5, PANTRY_ID);
            statement.executeUpdate();
        }
    }
}
