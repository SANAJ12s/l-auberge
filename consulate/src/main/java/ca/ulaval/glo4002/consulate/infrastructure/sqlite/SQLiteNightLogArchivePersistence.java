package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.DepartureFact;
import ca.ulaval.glo4002.consulate.domain.Fact;
import ca.ulaval.glo4002.consulate.domain.FactArchive;
import ca.ulaval.glo4002.consulate.domain.FactType;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.domain.NightLogArchive;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.species.SpeciesFactory;

import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.setNullableInteger;

class SQLiteNightLogArchivePersistence {

    private static final String NIGHT = "night";
    private static final String EXISTENCE_NUMBER = "existence_number";
    private static final String DIMENSION = "dimension";
    private static final String MASS_KG = "mass_kg";
    private static final String SPECIES = "species";
    private static final SpeciesFactory speciesFactory = new SpeciesFactory();

    private static final String SELECT_NIGHT_LOGS_SQL = "SELECT night FROM night_log ORDER BY position";
    private static final String SELECT_NIGHT_FACTS_SQL = """
            SELECT night, type, existence_number, dimension, mass_kg, species
            FROM night_fact ORDER BY night, position
            """;
    private static final String INSERT_NIGHT_LOG_SQL = "INSERT INTO night_log (position, night) VALUES (?, ?)";
    private static final String INSERT_NIGHT_FACT_SQL = """
            INSERT INTO night_fact (night, position, type, existence_number, dimension, mass_kg, species)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String DELETE_NIGHT_FACTS_SQL = "DELETE FROM night_fact";
    private static final String DELETE_NIGHT_LOGS_SQL = "DELETE FROM night_log";

    private final Connection connection;

    SQLiteNightLogArchivePersistence(Connection connection) {
        this.connection = connection;
    }

    NightLogArchive load() throws SQLException {
        Map<Integer, FactArchive> factsByNight = loadFactsByNight();
        List<NightLog> nightLogs = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_NIGHT_LOGS_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                int night = resultSet.getInt(NIGHT);
                nightLogs.add(new NightLog(night, factsByNight.getOrDefault(night, new FactArchive())));
            }
        }
        return new NightLogArchive(nightLogs);
    }

    void save(List<NightLog> nightLogs) throws SQLException {
        try (PreparedStatement logStatement = connection.prepareStatement(INSERT_NIGHT_LOG_SQL);
                PreparedStatement factStatement = connection.prepareStatement(INSERT_NIGHT_FACT_SQL)) {
            for (int position = 0; position < nightLogs.size(); position++) {
                NightLog nightLog = nightLogs.get(position);
                logStatement.setInt(1, position);
                logStatement.setInt(2, nightLog.getNight());
                logStatement.addBatch();
                addFacts(factStatement, nightLog);
            }
            logStatement.executeBatch();
            factStatement.executeBatch();
        }
    }

    void deleteAll() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(DELETE_NIGHT_FACTS_SQL);
            statement.executeUpdate(DELETE_NIGHT_LOGS_SQL);
        }
    }

    private Map<Integer, FactArchive> loadFactsByNight() throws SQLException {
        Map<Integer, FactArchive> factsByNight = new HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_NIGHT_FACTS_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                factsByNight.computeIfAbsent(resultSet.getInt(NIGHT), night -> new FactArchive())
                        .addFact(toFact(resultSet));
            }
        }
        return factsByNight;
    }

    private Fact toFact(ResultSet resultSet) throws SQLException {
        String existenceNumber = resultSet.getString(EXISTENCE_NUMBER);
        return switch (FactType.valueOf(resultSet.getString("type"))) {
            case TRAVELLER_ADMITTED -> new ArrivalFact(
                    existenceNumber,
                    HomeDimension.valueOf(resultSet.getString(DIMENSION)),
                    resultSet.getInt(MASS_KG),
                    speciesFactory.createSpecies(resultSet.getString(SPECIES)));
            case TRAVELLER_LEFT -> new DepartureFact(existenceNumber);
        };
    }

    private void addFacts(PreparedStatement statement, NightLog nightLog) throws SQLException {
        List<Fact> facts = nightLog.getFacts();
        for (int position = 0; position < facts.size(); position++) {
            Fact fact = facts.get(position);
            statement.setInt(1, nightLog.getNight());
            statement.setInt(2, position);
            statement.setString(3, fact.getFactType().name());
            switch (fact) {
                case ArrivalFact arrivalFact -> {
                    statement.setString(4, arrivalFact.getExistenceNumber());
                    statement.setString(5, arrivalFact.getHomeDimension().name());
                    statement.setInt(6, arrivalFact.getMassKg());
                    statement.setString(7, arrivalFact.getSpecies().type().name());
                }
                case DepartureFact departureFact -> {
                    statement.setString(4, departureFact.getExistenceNumber());
                    statement.setString(5, null);
                    setNullableInteger(statement, 6, null);
                    statement.setString(7, null);
                }
                default -> {
                    statement.setString(4, null);
                    statement.setString(5, null);
                    setNullableInteger(statement, 6, null);
                    statement.setString(7, null);
                }
            }
            statement.addBatch();
        }
    }
}
