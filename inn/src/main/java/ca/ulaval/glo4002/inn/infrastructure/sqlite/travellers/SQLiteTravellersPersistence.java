package ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stays;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteConnectionFactory;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.stays.SQLiteStaysPersistence;

public class SQLiteTravellersPersistence {

    private static final int TRAVELLERS_ID = 1;

    private static final String SELECT_TRAVELLERS_SQL = """
            SELECT existence_number, traveller_name, species, mass_kg,
                   home_dimension, departure_cause
            FROM traveller
            WHERE travellers_id = ?
            ORDER BY existence_number
            """;

    private static final String SAVE_TRAVELLERS_SQL = """
            INSERT INTO travellers (id)
            VALUES (?)
            ON CONFLICT(id) DO NOTHING
            """;

    private static final String SAVE_TRAVELLER_SQL = """
            INSERT INTO traveller (
                existence_number,
                travellers_id,
                traveller_name,
                species,
                mass_kg,
                home_dimension,
                departure_cause
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String DELETE_TRAVELLERS_SQL = """
            DELETE FROM traveller
            WHERE travellers_id = ?
            """;

    private final SQLiteConnectionFactory connectionFactory;
    private final SQLiteStaysPersistence staysPersistence;

    public SQLiteTravellersPersistence(SQLiteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
        this.staysPersistence = new SQLiteStaysPersistence(connectionFactory);
    }

    SQLiteTravellersPersistence(
            SQLiteConnectionFactory connectionFactory,
            SQLiteStaysPersistence staysPersistence) {
        this.connectionFactory = connectionFactory;
        this.staysPersistence = staysPersistence;
    }

    public Travellers load() {
        return loadTravellers();
    }

    public void save(Travellers travellers) {
        saveTravellersTable();
        saveTravellers(travellers);
    }

    private void saveTravellers(Travellers travellers) {
        try (Connection connection = connectionFactory.openConnection()) {
            deleteTravellers(connection);

            for (Traveller traveller : travellers.values()) {
                saveTraveller(connection, traveller);
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Unable to save travellers in SQLite database",
                    exception);
        }
    }

    private void saveTraveller(Connection connection, Traveller traveller) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SAVE_TRAVELLER_SQL)) {

            statement.setString(1, traveller.getExistenceNumber().value());
            statement.setInt(2, TRAVELLERS_ID);
            statement.setString(3, traveller.getTravellerName());
            statement.setString(4, traveller.getSpecies().toString());
            statement.setInt(5, traveller.getTravellerMassKg());
            statement.setString(6, traveller.getHomeDimension().toString());

            if (traveller.getDeparture() != null) {
                statement.setString(7, traveller.getDeparture().cause().toString());
            } else {
                statement.setNull(7, java.sql.Types.VARCHAR);
            }

            statement.executeUpdate();
        }

        staysPersistence.save(traveller.getStays(), traveller.getExistenceNumber().value());
    }

    private void deleteTravellers(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_TRAVELLERS_SQL)) {

            statement.setInt(1, TRAVELLERS_ID);
            statement.executeUpdate();
        }
    }

    private void saveTravellersTable() {
        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(SAVE_TRAVELLERS_SQL)) {

            statement.setInt(1, TRAVELLERS_ID);
            statement.executeUpdate();

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Unable to save travellers in SQLite database",
                    exception);
        }
    }

    private Travellers loadTravellers() {
        Travellers travellers = new Travellers();

        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(SELECT_TRAVELLERS_SQL)) {

            statement.setInt(1, TRAVELLERS_ID);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    ExistenceNumber existenceNumber = new ExistenceNumber(resultSet.getString("existence_number"));
                    String travellerName = resultSet.getString("traveller_name");
                    Species species = Species.valueOf(resultSet.getString("species"));
                    int massKg = resultSet.getInt("mass_kg");

                    HomeDimension homeDimension = HomeDimension.valueOf(resultSet.getString("home_dimension"));

                    Stays stays = staysPersistence.load(existenceNumber.value());

                    Traveller traveller = new Traveller(
                            existenceNumber,
                            travellerName,
                            species,
                            massKg,
                            homeDimension,
                            stays);

                    travellers.put(existenceNumber, traveller);
                }
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Unable to load travellers from SQLite database",
                    exception);
        }

        return travellers;
    }
}
