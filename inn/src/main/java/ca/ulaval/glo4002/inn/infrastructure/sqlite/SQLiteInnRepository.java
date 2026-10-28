package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.FrontDesk;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.actions.SQLiteEmploymentActionsPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.actions.SQLiteFoodActionsPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.actions.SQLiteRoomActionsPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.dormitory.SQLiteDormitoryPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.lastNightSummary.SQLiteLastNightSummaryPersistence;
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
    private final SQLiteFoodActionsPersistence foodActionsPersistence;
    private final SQLiteRoomActionsPersistence roomActionsPersistence;
    private final SQLiteEmploymentActionsPersistence employmentActionsPersistence;
    private final SQLiteLastNightSummaryPersistence lastNightSummaryPersistence;
    private Inn inn;

    public SQLiteInnRepository(Path databasePath) {
        SQLiteConnectionFactory connectionFactory = new SQLiteConnectionFactory(databasePath);
        new SQLiteDatabaseInitializer(connectionFactory).initialize();
        database = new SQLiteDatabase(connectionFactory);
        pantryPersistence = new SQLitePantryPersistence(database);
        dormitoryPersistence = new SQLiteDormitoryPersistence(database);
        travellersPersistence = new SQLiteTravellersPersistence(database);
        staffPersistence = new SQLiteStaffPersistence(database);
        foodActionsPersistence = new SQLiteFoodActionsPersistence(database);
        roomActionsPersistence = new SQLiteRoomActionsPersistence(database);
        employmentActionsPersistence = new SQLiteEmploymentActionsPersistence(database);
        lastNightSummaryPersistence = new SQLiteLastNightSummaryPersistence(database);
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
        foodActionsPersistence.save(inn.getFrontDesk().getFoodActions());
        roomActionsPersistence.save(inn.getFrontDesk().getRoomActions());
        employmentActionsPersistence.save(inn.getFrontDesk().getEmploymentActions());
        lastNightSummaryPersistence.save(inn.getLastNightSummary());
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
        FrontDesk frontDesk = new FrontDesk(foodActionsPersistence.load(), roomActionsPersistence.load(),
                employmentActionsPersistence.load());
        return new Inn(currentNights.getFirst(), pantryPersistence.load(), dormitoryPersistence.load(),
                travellersPersistence.load(), staffPersistence.load(), frontDesk, lastNightSummaryPersistence.load());
    }

    private Integer readCurrentNight(ResultSet resultSet) throws SQLException {
        return resultSet.getInt("current_night");
    }
}
