package ca.ulaval.glo4002.inn.infrastructure.sqlite.staff;

import java.sql.ResultSet;
import java.sql.SQLException;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.Post;
import ca.ulaval.glo4002.inn.domain.staff.Staff;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;

public class SQLiteStaffPersistence {

    private static final String SELECT_EMPLOYEES_SQL = """
            SELECT staff_name, species, consecutive_nights, exhausted, current_post, current_food_type
            FROM employees
            ORDER BY id
            """;
    private static final String DELETE_EMPLOYEES_SQL = "DELETE FROM employees";
    private static final String INSERT_EMPLOYEE_SQL = """
            INSERT INTO employees (staff_name, species, consecutive_nights, exhausted, current_post, current_food_type)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private final SQLiteDatabase database;

    public SQLiteStaffPersistence(SQLiteDatabase database) {
        this.database = database;
    }

    public Staff load() {
        Staff staff = new Staff();
        staff.getAllEmployees().addAll(database.query(SELECT_EMPLOYEES_SQL, this::readEmployee));
        return staff;
    }

    public void save(Staff staff) {
        database.update(DELETE_EMPLOYEES_SQL);
        for (Employee employee : staff.getAllEmployees()) {
            database.update(INSERT_EMPLOYEE_SQL, employee.getName(), employee.getSpecies(),
                    employee.getConsecutiveNights(), employee.isExhausted(), employee.getCurrentPost(),
                    employee.getCurrentFoodType());
        }
    }

    private Employee readEmployee(ResultSet resultSet) throws SQLException {
        return new Employee(resultSet.getString("staff_name"), Species.valueOf(resultSet.getString("species")),
                resultSet.getInt("consecutive_nights"), resultSet.getBoolean("exhausted"),
                SQLiteDatabase.nullableEnum(resultSet, "current_post", Post.class),
                SQLiteDatabase.nullableEnum(resultSet, "current_food_type", FoodType.class));
    }
}
