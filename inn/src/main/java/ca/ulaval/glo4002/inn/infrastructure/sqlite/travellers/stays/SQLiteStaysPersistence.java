package ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.stays;

import java.sql.ResultSet;
import java.sql.SQLException;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayHistory;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;

public class SQLiteStaysPersistence {

    private static final String SELECT_STAYS_SQL = """
            SELECT status, reserved_at_night, room_package, stay_duration, room_number, first_night, last_night,
                   refusal_reason, total_billed_amount, last_meal_satisfied
            FROM stays
            WHERE traveller_existence_number = ?
            ORDER BY id
            """;
    private static final String DELETE_STAYS_SQL = "DELETE FROM stays";
    private static final String INSERT_STAY_SQL = """
            INSERT INTO stays (traveller_existence_number, status, reserved_at_night, room_package, stay_duration,
                               room_number, first_night, last_night, refusal_reason, total_billed_amount,
                               last_meal_satisfied)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private final SQLiteDatabase database;

    public SQLiteStaysPersistence(SQLiteDatabase database) {
        this.database = database;
    }

    public StayHistory load(String existenceNumber) {
        StayHistory stayHistory = new StayHistory();
        database.query(SELECT_STAYS_SQL, this::readStay, existenceNumber).forEach(stayHistory::addStay);
        return stayHistory;
    }

    public void deleteAll() {
        database.update(DELETE_STAYS_SQL);
    }

    public void save(String existenceNumber, StayHistory stayHistory) {
        for (Stay stay : stayHistory.getAll()) {
            database.update(INSERT_STAY_SQL, existenceNumber, stay.getStatus(), stay.getReservedAtNight(),
                    stay.getRoomPackage(), stay.getStayDuration(), roomNumberOf(stay), stay.getFirstNight(),
                    stay.getLastNight(), stay.getRefusalReason(), stay.getTotalBilledAmount().getAmount(),
                    stay.getLastMealSatisfied());
        }
    }

    private Stay readStay(ResultSet resultSet) throws SQLException {
        Integer roomNumber = SQLiteDatabase.nullableInt(resultSet, "room_number");
        return new Stay(Status.valueOf(resultSet.getString("status")), resultSet.getInt("reserved_at_night"),
                RoomPackage.valueOf(resultSet.getString("room_package")), resultSet.getInt("stay_duration"),
                roomNumber == null ? null : new RoomNumber(roomNumber),
                SQLiteDatabase.nullableInt(resultSet, "first_night"),
                SQLiteDatabase.nullableInt(resultSet, "last_night"),
                SQLiteDatabase.nullableEnum(resultSet, "refusal_reason", StayRefusal.class),
                new Piece(resultSet.getBigDecimal("total_billed_amount")),
                SQLiteDatabase.nullableBoolean(resultSet, "last_meal_satisfied"));
    }

    private Integer roomNumberOf(Stay stay) {
        return stay.getRoomNumber() == null ? null : stay.getRoomNumber().roomNumber();
    }
}
