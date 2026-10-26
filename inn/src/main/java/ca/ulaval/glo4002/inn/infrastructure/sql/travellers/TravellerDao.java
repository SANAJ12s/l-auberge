package ca.ulaval.glo4002.inn.infrastructure.sql.travellers;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;

public class TravellerDao {

    private static final String SELECT_ALL_SQL = "SELECT existance_number, traveller_name, species, mass_kg,"
            + " home_dimension FROM travellers";
    private static final String DELETE_ALL_SQL = "DELETE FROM travellers";
    private static final String INSERT_SQL = "INSERT INTO travellers (existance_number, traveller_name, species,"
            + " mass_kg, home_dimension) VALUES (?, ?, ?, ?, ?)";

    private final SqlStatementExecutor executor;

    public TravellerDao(SqlStatementExecutor executor) {
        this.executor = executor;
    }

    public List<TravellerRow> findAll() {
        return executor.query(SELECT_ALL_SQL, TravellerDao::readRow);
    }

    public void deleteAll() {
        executor.update(DELETE_ALL_SQL);
    }

    public void insertAll(List<TravellerRow> rows) {
        executor.insertAll(INSERT_SQL, rows, TravellerDao::bindRow);
    }

    private static TravellerRow readRow(ResultSet resultSet) throws SQLException {
        return new TravellerRow(resultSet.getString("existance_number"), resultSet.getString("traveller_name"),
                resultSet.getString("species"), resultSet.getInt("mass_kg"), resultSet.getString("home_dimension"));
    }

    private static void bindRow(PreparedStatement statement, TravellerRow row) throws SQLException {
        statement.setString(1, row.existanceNumber());
        statement.setString(2, row.travellerName());
        statement.setString(3, row.species());
        statement.setInt(4, row.massKg());
        statement.setString(5, row.homeDimension());
    }
}
