package ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.stays;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.stays.*;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteConnectionFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SQLiteStaysPersistence {


    private static final String SAVE_STAY_SQL = """
            INSERT INTO stay (
                traveller_existance_number,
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


    private static final String SELECT_STAY_SQL = """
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
            WHERE traveller_existance_number = ?
            ORDER BY id
            """;

    private static final String DELETE_STAYS_SQL = """
            DELETE FROM stay
            WHERE traveller_existance_number = ?
    """;

    private final SQLiteConnectionFactory connectionFactory;

    public SQLiteStaysPersistence(SQLiteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void save(Stays stays, String traveller_existance_number) {
        saveStays(stays, traveller_existance_number);
    }

    private void saveStays(Stays stays, String travellerExistanceNumber) {
        try (Connection connection = connectionFactory.openConnection()) {
            deleteStays(connection, travellerExistanceNumber);

            for (Stay stay : stays) {
                saveStay(connection, stay, travellerExistanceNumber);
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Unable to save stays in SQLite database",
                    exception
            );
        }
    }

    private void deleteStays(Connection connection, String travellerExistanceNumber) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_STAYS_SQL)) {

            statement.setString(1, travellerExistanceNumber);
            statement.executeUpdate();
        }
    }

    private void saveStay(Connection connection, Stay stay, String travellerExistanceNumber) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SAVE_STAY_SQL)) {
            statement.setString(1, travellerExistanceNumber);
            statement.setString(2, stay.getStatus().toString());
            statement.setInt(3, stay.getReservedAtNight().night());
            statement.setString(4, stay.getRoomPackage().toString());
            statement.setInt(5, stay.getStayDuration().nights());

            if (stay.getRoomNumber() != null) {
                statement.setInt(6, stay.getRoomNumber().roomNumber());
            } else {
                statement.setNull(6, java.sql.Types.INTEGER);
            }

            if (stay.getFirstNight() != null) {
                statement.setInt(7, stay.getFirstNight().night());
            } else {
                statement.setNull(7, java.sql.Types.INTEGER);
            }

            if (stay.getLastNight() != null) {
                statement.setInt(8, stay.getLastNight().night());
            } else {
                statement.setNull(8, java.sql.Types.INTEGER);
            }

            if (stay.getRefusalReason() != null) {
                statement.setString(9, stay.getRefusalReason().toString());
            } else {
                statement.setNull(9, java.sql.Types.VARCHAR);
            }

            statement.setFloat(10, stay.getTotalBilledAmount().getAmount());

            statement.executeUpdate();
        }
    }

    public Stays load(String travellerExistanceNumber) {
        return loadStays(travellerExistanceNumber);
    }

    private Stays loadStays(String travellerExistanceNumber) {
        Stays stays = new Stays();

        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SELECT_STAY_SQL)) {

            statement.setString(1, travellerExistanceNumber);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Status status = Status.valueOf(resultSet.getString("status"));
                    ReservedAtNight reservedAtNight = new ReservedAtNight(resultSet.getInt("reserved_at_night"));
                    RoomPackage roomPackage = RoomPackage.valueOf(resultSet.getString("room_package"));
                    StayDuration stayDuration = new StayDuration(resultSet.getInt("stay_duration"));
                    String refusalReasonValue = resultSet.getString("refusal_reason");
                    RefusalReason refusalReason = refusalReasonValue == null
                            ? null
                            : RefusalReason.valueOf(refusalReasonValue);
                    RoomNumber roomNumber = new RoomNumber(resultSet.getInt("room_number"));
                    Piece totalBilledAmount = new Piece(resultSet.getFloat("total_billed_amount"));

                    Stay stay = new Stay(
                            status,
                            reservedAtNight,
                            roomPackage,
                            stayDuration,
                            roomNumber,
                            refusalReason
                    );
                    stay.setTotalBilledAmount(totalBilledAmount);

                    stays.addStay(stay);
                }
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Unable to load stays from SQLite database",
                    exception
            );
        }

        return stays;
    }
}