package ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers;

import java.sql.ResultSet;
import java.sql.SQLException;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Cause;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departure;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityFactory;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.stays.SQLiteStayHistoryPersistence;

public class SQLiteTravellerRegistryPersistence {

    private static final String SELECT_TRAVELLERS_SQL = """
            SELECT existence_number, traveller_name, species, mass_kg, home_dimension, departure_cause
            FROM travellerRegistry
            """;
    private static final String DELETE_TRAVELLERS_SQL = "DELETE FROM travellerRegistry";
    private static final String INSERT_TRAVELLER_SQL = """
            INSERT INTO travellerRegistry (existence_number, traveller_name, species, mass_kg, home_dimension, departure_cause)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private final SQLiteDatabase database;
    private final SQLiteStayHistoryPersistence stayHistoryPersistence;
    private final SpeciesFactory speciesFactory;

    public SQLiteTravellerRegistryPersistence(SQLiteDatabase database, SpeciesFactory speciesFactory,
            AmenityFactory amenityFactory) {
        this.database = database;
        this.stayHistoryPersistence = new SQLiteStayHistoryPersistence(database, amenityFactory);
        this.speciesFactory = speciesFactory;
    }

    public TravellerRegistry load() {
        return new TravellerRegistry(database.query(SELECT_TRAVELLERS_SQL, this::readTraveller));
    }

    public void save(TravellerRegistry travellerRegistry) {
        stayHistoryPersistence.deleteAll();
        database.update(DELETE_TRAVELLERS_SQL);
        travellerRegistry.getAll().forEach(this::saveTraveller);
    }

    private Traveller readTraveller(ResultSet resultSet) throws SQLException {
        ExistenceNumber existenceNumber = new ExistenceNumber(resultSet.getString("existence_number"));
        Cause departureCause = SQLiteDatabase.nullableEnum(resultSet, "departure_cause", Cause.class);
        return new Traveller(existenceNumber, resultSet.getString("traveller_name"),
                speciesFactory.createSpecies(resultSet.getString("species")), resultSet.getInt("mass_kg"),
                HomeDimension.valueOf(resultSet.getString("home_dimension")),
                stayHistoryPersistence.load(existenceNumber.value()),
                departureCause == null ? null : new Departure(existenceNumber, departureCause));
    }

    private void saveTraveller(Traveller traveller) {
        String existenceNumber = traveller.getExistenceNumber().value();
        database.update(INSERT_TRAVELLER_SQL, existenceNumber, traveller.getTravellerName(),
                traveller.getSpeciesType(), traveller.getTravellerMassKg(), traveller.getHomeDimension(),
                departureCauseOf(traveller));
        stayHistoryPersistence.save(existenceNumber, traveller.getStayHistory());
    }

    private Cause departureCauseOf(Traveller traveller) {
        return traveller.getDeparture() == null ? null : traveller.getDeparture().cause();
    }
}
