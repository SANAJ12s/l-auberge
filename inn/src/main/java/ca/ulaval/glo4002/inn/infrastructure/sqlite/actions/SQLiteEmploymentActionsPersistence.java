package ca.ulaval.glo4002.inn.infrastructure.sqlite.actions;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;

public class SQLiteEmploymentActionsPersistence {

    private static final String SELECT_EMPLOYEE_HIRINGS_SQL = """
            SELECT staff_name, species
            FROM pending_employee_hirings
            ORDER BY position
            """;
    private static final String DELETE_EMPLOYEE_HIRINGS_SQL = "DELETE FROM pending_employee_hirings";
    private static final String INSERT_EMPLOYEE_HIRING_SQL = """
            INSERT INTO pending_employee_hirings (position, staff_name, species)
            VALUES (?, ?, ?)
            """;

    private final SQLiteDatabase database;

    public SQLiteEmploymentActionsPersistence(SQLiteDatabase database) {
        this.database = database;
    }

    public List<Action> load() {
        return database.query(SELECT_EMPLOYEE_HIRINGS_SQL, this::readHireEmployee);
    }

    public void save(List<Action> actions) {
        database.update(DELETE_EMPLOYEE_HIRINGS_SQL);
        for (int position = 0; position < actions.size(); position++) {
            save(position, actions.get(position));
        }
    }

    private Action readHireEmployee(ResultSet resultSet) throws SQLException {
        return new HireEmployeeAction(resultSet.getString("staff_name"),
                Species.valueOf(resultSet.getString("species")));
    }

    private void save(int position, Action action) {
        switch (action) {
            case HireEmployeeAction(String staffName, Species species) -> {
                database.update(INSERT_EMPLOYEE_HIRING_SQL, position, staffName, species);
            }
            default -> throw new IllegalStateException(
                    "Unsupported employment action: " + action.getClass().getSimpleName());
        }
    }
}
