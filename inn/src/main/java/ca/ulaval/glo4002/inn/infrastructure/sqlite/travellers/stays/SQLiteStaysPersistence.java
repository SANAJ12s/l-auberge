package ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.stays;

import java.sql.ResultSet;
import java.sql.SQLException;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RefusalReason;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stays;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;

public class SQLiteStaysPersistence {

    private static final String SELECT_STAYS_SQL = """
            SELECT status, reserved_at_night, room_package, stay_duration, room_number, first_night, last_night,
                   refusal_reason, total_billed_amount
            FROM stays
            WHERE traveller_existence_number = ?
            ORDER BY id
            """;
    private static final String DELETE_STAYS_SQL = "DELETE FROM stays";
    private static final String INSERT_STAY_SQL = """
            INSERT INTO stays (traveller_existence_number, status, reserved_at_night, room_package, stay_duration,
                               room_number, first_night, last_night, refusal_reason, total_billed_amount)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private final SQLiteDatabase database;

    public SQLiteStaysPersistence(SQLiteDatabase database) {
        this.database = database;
    }

    public Stays load(String existenceNumber) {
        Stays stays = new Stays();
        database.query(SELECT_STAYS_SQL, this::readStay, existenceNumber).forEach(stays::addStay);
        return stays;
    }

    public void deleteAll() {
        database.update(DELETE_STAYS_SQL);
    }

    public void save(String existenceNumber, Stays stays) {
        for (Stay stay : stays) {
            database.update(INSERT_STAY_SQL, existenceNumber, stay.getStatus(), stay.getReservedAtNight(),
                    stay.getRoomPackage(), stay.getStayDuration(), roomNumberOf(stay), stay.getFirstNight(),
                    stay.getLastNight(), stay.getRefusalReason(), stay.getTotalBilledAmount().getAmount());
        }
    }

    private Stay readStay(ResultSet resultSet) throws SQLException {
        Stay stay = new Stay(Status.valueOf(resultSet.getString("status")), resultSet.getInt("reserved_at_night"),
                RoomPackage.valueOf(resultSet.getString("room_package")), resultSet.getInt("stay_duration"),
                new RoomNumber(resultSet.getInt("room_number")),
                SQLiteDatabase.nullableEnum(resultSet, "refusal_reason", RefusalReason.class));
        stay.setTotalBilledAmount(new Piece(resultSet.getFloat("total_billed_amount")));
        return stay;
    }

    private Integer roomNumberOf(Stay stay) {
        return stay.getRoomNumber() == null ? null : stay.getRoomNumber().roomNumber();
    }
}
