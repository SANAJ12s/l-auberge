package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummarySnapshotter;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.staff.EmployeeDispatcher;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.dormitory.SQLiteDormitoryPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.pantry.SQLitePantryPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.staff.SQLiteStaffPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.SQLiteTravellersPersistence;

public class SQLiteInnRepository implements InnRepository {

    private static final String SELECT_CURRENT_NIGHT_SQL = "SELECT current_night FROM inn";
    private static final String DELETE_INN_SQL = "DELETE FROM inn";
    private static final String INSERT_INN_SQL = "INSERT INTO inn (current_night) VALUES (?)";

    private final SQLiteDatabase database;
    private final SQLitePantryPersistence pantryPersistence;
    private final SQLiteDormitoryPersistence dormitoryPersistence;
    private final SQLiteTravellersPersistence travellersPersistence;
    private final SQLiteStaffPersistence staffPersistence;
    private Inn inn;

    public SQLiteInnRepository(Path databasePath) {
        SQLiteConnectionFactory connectionFactory = new SQLiteConnectionFactory(databasePath);
        new SQLiteDatabaseInitializer(connectionFactory).initialize();
        database = new SQLiteDatabase(connectionFactory);
        pantryPersistence = new SQLitePantryPersistence(database);
        dormitoryPersistence = new SQLiteDormitoryPersistence(database);
        travellersPersistence = new SQLiteTravellersPersistence(database);
        staffPersistence = new SQLiteStaffPersistence(database);
        inn = loadInn();
    }

    @Override
    public Inn getInn() {
        return inn;
    }

    @Override
    public void save(Inn inn) {
        pantryPersistence.save(inn.getPantry());
        dormitoryPersistence.save(inn.getDormitory());
        travellersPersistence.save(inn.getTravellers());
        staffPersistence.save(inn.getStaff());
        database.update(DELETE_INN_SQL);
        database.update(INSERT_INN_SQL, inn.getCurrentNight());
        this.inn = inn;
    }

    private Inn loadInn() {
        List<Integer> currentNights = database.query(SELECT_CURRENT_NIGHT_SQL, this::readCurrentNight);
        if (currentNights.isEmpty()) {
            Inn newInn = new Inn();
            save(newInn);
            return newInn;
        }
        Pantry pantry = pantryPersistence.load();
        return new Inn(currentNights.getFirst(), pantry, dormitoryPersistence.load(), travellersPersistence.load(),
                new LastNightSummarySnapshotter(pantry, new Departures()), staffPersistence.load(),
                new EmployeeDispatcher());
    }

    private Integer readCurrentNight(ResultSet resultSet) throws SQLException {
        return resultSet.getInt("current_night");
    }
}
