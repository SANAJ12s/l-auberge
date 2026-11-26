package ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers;

import java.sql.ResultSet;
import java.sql.SQLException;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Cause;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departure;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityFactory;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.stays.SQLiteStaysPersistence;

public class SQLiteTravellersPersistence {

    private static final String SELECT_TRAVELLERS_SQL = """
            SELECT existence_number, traveller_name, species, mass_kg, home_dimension, departure_cause
            FROM travellers
            """;
    private static final String DELETE_TRAVELLERS_SQL = "DELETE FROM travellers";
    private static final String INSERT_TRAVELLER_SQL = """
            INSERT INTO travellers (existence_number, traveller_name, species, mass_kg, home_dimension, departure_cause)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private final SQLiteDatabase database;
    private final SQLiteStaysPersistence staysPersistence;
    private final SpeciesFactory speciesFactory;

    public SQLiteTravellersPersistence(SQLiteDatabase database, SpeciesFactory speciesFactory,
            AmenityFactory amenityFactory) {
        this.database = database;
        this.staysPersistence = new SQLiteStaysPersistence(database, amenityFactory);
        this.speciesFactory = speciesFactory;
    }

    public Travellers load() {
        return new Travellers(database.query(SELECT_TRAVELLERS_SQL, this::readTraveller));
    }

    public void save(Travellers travellers) {
        staysPersistence.deleteAll();
        database.update(DELETE_TRAVELLERS_SQL);
        travellers.getAll().forEach(this::saveTraveller);
    }

    private Traveller readTraveller(ResultSet resultSet) throws SQLException {
        ExistenceNumber existenceNumber = new ExistenceNumber(resultSet.getString("existence_number"));
        Cause departureCause = SQLiteDatabase.nullableEnum(resultSet, "departure_cause", Cause.class);
        return new Traveller(existenceNumber, resultSet.getString("traveller_name"),
                speciesFactory.createSpecies(resultSet.getString("species")), resultSet.getInt("mass_kg"),
                HomeDimension.valueOf(resultSet.getString("home_dimension")),
                staysPersistence.load(existenceNumber.value()),
                departureCause == null ? null : new Departure(existenceNumber, departureCause));
    }

    private void saveTraveller(Traveller traveller) {
        String existenceNumber = traveller.getExistenceNumber().value();
        database.update(INSERT_TRAVELLER_SQL, existenceNumber, traveller.getTravellerName(),
                traveller.getSpeciesType(), traveller.getTravellerMassKg(), traveller.getHomeDimension(),
                departureCauseOf(traveller));
        staysPersistence.save(existenceNumber, traveller.getStayHistory());
    }

    private Cause departureCauseOf(Traveller traveller) {
        return traveller.getDeparture() == null ? null : traveller.getDeparture().cause();
    }
}
