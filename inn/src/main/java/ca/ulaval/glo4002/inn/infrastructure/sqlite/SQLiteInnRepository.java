package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ca.ulaval.glo4002.inn.domain.Dormitory;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummarySnapshotter;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.staff.EmployeeDispatcher;
import ca.ulaval.glo4002.inn.domain.staff.Staff;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.pantry.SQLitePantryPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.rooms.SQLiteRoomsPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.rooms.rejections.SQLiteRejectedRoomsPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.SQLiteTravellersPersistence;

public class SQLiteInnRepository implements InnRepository {

    private static final int INN_ID = 1;
    private static final int PANTRY_ID = 1;
    private static final int ROOMS_ID = 1;
    private static final int REJECTED_ROOMS_ID = 1;
    private static final int TRAVELLERS_ID = 1;

    private static final String SELECT_CURRENT_NIGHT_SQL = "SELECT current_night FROM inn WHERE id = ?";

    private static final String SAVE_CURRENT_NIGHT_SQL = """
            INSERT INTO inn (id, current_night, pantry_id, rooms_id, rejected_rooms_id, travellers_id)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET current_night = excluded.current_night
            """;

    private final SQLiteConnectionFactory connectionFactory;
    private final SQLitePantryPersistence pantryPersistence;
    private final SQLiteRoomsPersistence roomsPersistence;
    private final SQLiteRejectedRoomsPersistence rejectedRoomsPersistence;
    private final SQLiteTravellersPersistence travellersPersistence;

    private Inn inn;

    public SQLiteInnRepository(Path databasePath) {
        this(new SQLiteConnectionFactory(databasePath));
    }

    public SQLiteInnRepository(SQLiteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
        SQLiteDatabaseInitializer databaseInitializer = new SQLiteDatabaseInitializer(connectionFactory);
        databaseInitializer.initialize();
        this.pantryPersistence = new SQLitePantryPersistence(connectionFactory);
        this.roomsPersistence = new SQLiteRoomsPersistence(connectionFactory);
        this.rejectedRoomsPersistence = new SQLiteRejectedRoomsPersistence(connectionFactory);
        this.travellersPersistence = new SQLiteTravellersPersistence(connectionFactory);
        inn = loadInn();
    }

    public SQLiteInnRepository(
            SQLiteConnectionFactory connectionFactory,
            SQLitePantryPersistence pantryPersistence,
            SQLiteRoomsPersistence roomsPersistence,
            SQLiteRejectedRoomsPersistence rejectedRoomsPersistence,
            SQLiteTravellersPersistence travellersPersistence) {
        this.connectionFactory = connectionFactory;
        this.pantryPersistence = pantryPersistence;
        this.roomsPersistence = roomsPersistence;
        this.rejectedRoomsPersistence = rejectedRoomsPersistence;
        this.travellersPersistence = travellersPersistence;
    }

    @Override
    public Inn getInn() {
        return inn;
    }

    @Override
    public void save(Inn inn) {
        pantryPersistence.save(inn.getPantry());
        roomsPersistence.save(inn.getRooms());
        rejectedRoomsPersistence.save(inn.getRejectedRooms());
        travellersPersistence.save(inn.getTravellers());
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
                    Pantry pantry = pantryPersistence.load();
                    Rooms rooms = roomsPersistence.load();
                    RejectedRooms rejectedRooms = rejectedRoomsPersistence.load();
                    Travellers travellers = travellersPersistence.load();
                    Departures departures = new Departures();
                    return new Inn(currentNight, pantry, new Dormitory(rooms, rejectedRooms), travellers,
                            new LastNightSummarySnapshotter(pantry, departures), new Staff(),
                            new EmployeeDispatcher());
                }
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load inn from SQLite database", exception);
        }
        Inn newInn = new Inn();
        save(newInn);
        return newInn;
    }

    private void saveCurrentNight(int currentNight) {
        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(SAVE_CURRENT_NIGHT_SQL)) {
            statement.setInt(1, INN_ID);
            statement.setInt(2, currentNight);
            statement.setInt(3, PANTRY_ID);
            statement.setInt(4, ROOMS_ID);
            statement.setInt(5, REJECTED_ROOMS_ID);
            statement.setInt(6, TRAVELLERS_ID);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save inn in SQLite database", exception);
        }
    }
}
