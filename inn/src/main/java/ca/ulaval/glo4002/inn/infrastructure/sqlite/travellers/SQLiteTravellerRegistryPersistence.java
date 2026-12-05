package ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers;

import java.sql.ResultSet;
import java.sql.SQLException;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Cause;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departure;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityFactory;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.stays.SQLiteStayHistoryPersistence;

public class SQLiteTravellerRegistryPersistence {

    private static final String SELECT_TRAVELLERS_SQL = """
            SELECT existence_number, traveller_name, species, mass_kg, home_dimension, departure_cause,
                   current_form, copied_from
            FROM travellerRegistry
            """;
    private static final String DELETE_TRAVELLERS_SQL = "DELETE FROM travellerRegistry";
    private static final String INSERT_TRAVELLER_SQL = """
            INSERT INTO travellerRegistry (existence_number, traveller_name, species, mass_kg, home_dimension,
                                           departure_cause, current_form, copied_from)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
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
        return new Traveller(existenceNumber, resultSet.getString("traveller_name"), readSpecies(resultSet),
                resultSet.getInt("mass_kg"), HomeDimension.valueOf(resultSet.getString("home_dimension")),
                stayHistoryPersistence.load(existenceNumber.value()),
                departureCause == null ? null : new Departure(existenceNumber, departureCause));
    }

    private Species readSpecies(ResultSet resultSet) throws SQLException {
        Species species = speciesFactory.createSpecies(resultSet.getString("species"));
        String copiedFrom = resultSet.getString("copied_from");
        if (species instanceof Metamorph metamorph && copiedFrom != null) {
            metamorph.imitate(speciesFactory.createSpecies(resultSet.getString("current_form")),
                    new ExistenceNumber(copiedFrom));
        }
        return species;
    }

    private void saveTraveller(Traveller traveller) {
        String existenceNumber = traveller.getExistenceNumber().value();
        Metamorph imitatingMetamorph = imitatingMetamorphOf(traveller);
        database.update(INSERT_TRAVELLER_SQL, existenceNumber, traveller.getTravellerName(),
                traveller.getSpeciesType(), traveller.getTravellerMassKg(), traveller.getHomeDimension(),
                departureCauseOf(traveller), currentFormOf(imitatingMetamorph), copiedFromOf(imitatingMetamorph));
        stayHistoryPersistence.save(existenceNumber, traveller.getStayHistory());
    }

    private Cause departureCauseOf(Traveller traveller) {
        return traveller.getDeparture() == null ? null : traveller.getDeparture().cause();
    }

    private Metamorph imitatingMetamorphOf(Traveller traveller) {
        if (traveller.getSpecies() instanceof Metamorph metamorph && metamorph.copiedFrom() != null) {
            return metamorph;
        }
        return null;
    }

    private SpeciesType currentFormOf(Metamorph imitatingMetamorph) {
        return imitatingMetamorph == null ? null : imitatingMetamorph.currentForm();
    }

    private String copiedFromOf(Metamorph imitatingMetamorph) {
        return imitatingMetamorph == null ? null : imitatingMetamorph.copiedFrom().value();
    }
}
