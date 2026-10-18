package ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.stays;

import ca.ulaval.glo4002.inn.domain.travellers.stays.Stays;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteConnectionFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SQLiteStaysPersistence {
    private static final int STAYS_ID = 1;

    private static final String SAVE_STAYS_SQL = """
            INSERT INTO stays (id, traveller_id)
            VALUES (?, ?)
            ON CONFLICT(id) DO NOTHING
            """;

    private static final String SAVE_STAY_SQL = """
            INSERT INTO stay (
                stays_id,
                status,
                reserved_at_night,
                room_package,
                stay_duration,
                room_number,
                first_night,
                last_night,
                refusal_reason,
                total_billed_amount
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String LOAD_STAYS_SQL = """
            SELECT
                status,
                reserved_at_night,
                room_package,
                stay_duration,
                room_number,
                first_night,
                last_night,
                refusal_reason,
                total_billed_amount
            FROM stay
            WHERE stays_id = ?
            ORDER BY id
            """;

    private final SQLiteConnectionFactory connectionFactory;

    public SQLiteStaysPersistence(SQLiteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void save(String travellerExistanceNumber) {
    }

    public void load(Stays stays, String travellerExistanceNumber) {
    }
}