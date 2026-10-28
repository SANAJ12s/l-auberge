package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.files.FileStatus;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.files.PassageFiles;

import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.getMoney;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.getNullableInteger;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.setMoney;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.setNullableInteger;

/**
 * Loads and saves every visit's passage file with the connection of the current
 * transaction.
 */
class SQLitePassageFilesPersistence {

    private static final String EXISTENCE_NUMBER = "existence_number";
    private static final String DIMENSION = "dimension";
    private static final String MASS_KG = "mass_kg";
    private static final String SPECIES = "species";

    private static final String SELECT_PASSAGE_FILES_SQL = """
            SELECT existence_number, visit, dimension, mass_kg, species, opened_at_hearing, status,
                boarded_at_hearing, fee_paid
            FROM passage_file ORDER BY existence_number, visit
            """;
    private static final String INSERT_PASSAGE_FILE_SQL = """
            INSERT INTO passage_file (existence_number, visit, dimension, mass_kg, species, opened_at_hearing,
                status, boarded_at_hearing, fee_paid)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String DELETE_PASSAGE_FILES_SQL = "DELETE FROM passage_file";

    private final Connection connection;

    SQLitePassageFilesPersistence(Connection connection) {
        this.connection = connection;
    }

    PassageFiles load() throws SQLException {
        PassageFiles passageFiles = new PassageFiles();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_PASSAGE_FILES_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                PassageFile file = new PassageFile(
                        resultSet.getString(EXISTENCE_NUMBER),
                        resultSet.getInt("visit"),
                        HomeDimension.valueOf(resultSet.getString(DIMENSION)),
                        resultSet.getInt(MASS_KG),
                        Species.valueOf(resultSet.getString(SPECIES)),
                        resultSet.getInt("opened_at_hearing"),
                        FileStatus.valueOf(resultSet.getString("status")),
                        getNullableInteger(resultSet, "boarded_at_hearing"),
                        getMoney(resultSet, "fee_paid"));
                passageFiles.computeIfAbsent(file.getExistenceNumber(), existenceNumber -> new ArrayList<>())
                        .add(file);
            }
        }
        return passageFiles;
    }

    void save(List<PassageFile> passageFiles) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_PASSAGE_FILE_SQL)) {
            for (PassageFile file : passageFiles) {
                statement.setString(1, file.getExistenceNumber());
                statement.setInt(2, file.getVisit());
                statement.setString(3, file.getDimension().name());
                statement.setInt(4, file.getMassKg());
                statement.setString(5, file.getSpecies().name());
                statement.setInt(6, file.getOpenedAtHearing());
                statement.setString(7, file.getStatus().name());
                setNullableInteger(statement, 8, file.getBoardedAtHearing());
                setMoney(statement, 9, file.getFeePaid());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    void deleteAll() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(DELETE_PASSAGE_FILES_SQL);
        }
    }
}
