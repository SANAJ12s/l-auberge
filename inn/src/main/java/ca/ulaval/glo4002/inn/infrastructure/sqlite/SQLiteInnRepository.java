package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;

public class SQLiteInnRepository implements InnRepository {

    private static final int INN_ID = 1;
    /// a voir etat initiale car -1 posssible prem aubege
    private static final String SELECT_CURRENT_NIGHT_SQL = "SELECT current_night FROM inn WHERE id = ?";
    private static final String SAVE_CURRENT_NIGHT_SQL = """
            INSERT INTO inn (id, current_night)
            VALUES (?, ?)
            ON CONFLICT(id) DO UPDATE SET current_night = excluded.current_night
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
                    return new Inn(currentNight, new Pantry());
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
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save inn in SQLite database", exception);
        }
    }
}
