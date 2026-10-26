package ca.ulaval.glo4002.inn.infrastructure.sql;

import java.util.List;
import java.util.Optional;

public class InnDao {

    private static final String SELECT_CURRENT_NIGHT_SQL = "SELECT current_night FROM inn";
    private static final String DELETE_ALL_SQL = "DELETE FROM inn";
    private static final String INSERT_SQL = "INSERT INTO inn (current_night) VALUES (?)";

    private final SqlStatementExecutor executor;

    public InnDao(SqlStatementExecutor executor) {
        this.executor = executor;
    }

    public Optional<Integer> findCurrentNight() {
        return executor.query(SELECT_CURRENT_NIGHT_SQL, resultSet -> resultSet.getInt("current_night"))
                .stream()
                .findFirst();
    }

    public void saveCurrentNight(int currentNight) {
        executor.update(DELETE_ALL_SQL);
        executor.insertAll(INSERT_SQL, List.of(currentNight), (statement, night) -> statement.setInt(1, night));
    }
}
