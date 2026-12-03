package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityFactory;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.amenities.SQLiteRejectedAmenitiesPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.dormitory.SQLiteDormitoryPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.frontDesk.SQLiteFrontDeskPersistence;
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
    private final SQLiteFrontDeskPersistence frontDeskPersistence;
    private final SQLiteLastNightSummaryPersistence lastNightSummaryPersistence;
    private final SQLiteRejectedAmenitiesPersistence rejectedAmenitiesPersistence;
    private Inn inn;

    public SQLiteInnRepository(Path databasePath) {
        SQLiteConnectionFactory connectionFactory = new SQLiteConnectionFactory(databasePath);
        new SQLiteDatabaseInitializer(connectionFactory).initialize();
        database = new SQLiteDatabase(connectionFactory);
        DietFactory dietFactory = new DietFactory();
        SpeciesFactory speciesFactory = new SpeciesFactory();
        AmenityFactory amenityFactory = new AmenityFactory(dietFactory);
        pantryPersistence = new SQLitePantryPersistence(database);
        dormitoryPersistence = new SQLiteDormitoryPersistence(database);
        travellersPersistence = new SQLiteTravellersPersistence(database, speciesFactory, amenityFactory);
        staffPersistence = new SQLiteStaffPersistence(database, speciesFactory);
        frontDeskPersistence = new SQLiteFrontDeskPersistence(database, speciesFactory, amenityFactory);
        lastNightSummaryPersistence = new SQLiteLastNightSummaryPersistence(database);
        rejectedAmenitiesPersistence = new SQLiteRejectedAmenitiesPersistence(database);
        database.inTransaction(() -> inn = loadInn());
    }

    @Override
    public Inn getInn() {
        return inn;
    }

    @Override
    public void save(Inn inn) {
        database.inTransaction(() -> {
            pantryPersistence.save(inn.getPantry());
            dormitoryPersistence.save(inn.getLodgingOffice());
            travellersPersistence.save(inn.getTravellerRegistry());
            staffPersistence.save(inn.getStaffMembers());
            frontDeskPersistence.save(inn.getFrontDesk());
            lastNightSummaryPersistence.save(inn.getLastNightSummary());
            rejectedAmenitiesPersistence.save(inn.getRejectedAmenities());
            database.update(DELETE_INN_SQL);
            database.update(INSERT_INN_SQL, inn.getCurrentNight());
        });
        this.inn = inn;
    }

    private Inn loadInn() {
        List<Integer> currentNights = database.query(SELECT_CURRENT_NIGHT_SQL, this::readCurrentNight);
        if (currentNights.isEmpty()) {
            Inn newInn = new Inn();
            save(newInn);
            return newInn;
        }
        return new Inn(currentNights.getFirst(), pantryPersistence.load(), dormitoryPersistence.load(),
                travellersPersistence.load(), staffPersistence.load(), frontDeskPersistence.load(),
                lastNightSummaryPersistence.load(), rejectedAmenitiesPersistence.load());
    }

    private Integer readCurrentNight(ResultSet resultSet) throws SQLException {
        return resultSet.getInt("current_night");
    }
}
