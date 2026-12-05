package ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.stays;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Reservation;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayHistory;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayPeriod;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityFactory;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.ActiveState;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.BookedState;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.EndedState;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.RefusedState;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.StayState;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;

public class SQLiteStayHistoryPersistence {

    private static final String SELECT_STAYS_SQL = """
            SELECT traveller_existence_number, status, reserved_at_night, room_package, stay_duration, room_number,
                   first_night, last_night, refusal_reason, total_billed_amount, last_meal_satisfied, private_room,
                   ROW_NUMBER() OVER (ORDER BY id) - 1 AS stay_position
            FROM stays
            WHERE traveller_existence_number = ?
            ORDER BY id
            """;
    private static final String DELETE_STAYS_SQL = "DELETE FROM stays";
    private static final String INSERT_STAY_SQL = """
            INSERT INTO stays (traveller_existence_number, status, reserved_at_night, room_package, stay_duration,
                               room_number, first_night, last_night, refusal_reason, total_billed_amount,
                               last_meal_satisfied, private_room)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final Map<Status, BiFunction<StayPeriod, StayRefusal, StayState>> STATES = Map.of(
            Status.BOOKED, (period, refusalReason) -> new BookedState(period),
            Status.ACTIVE, (period, refusalReason) -> new ActiveState(period),
            Status.ENDED, (period, refusalReason) -> new EndedState(period),
            Status.REFUSED, (period, refusalReason) -> new RefusedState(refusalReason));

    private final SQLiteDatabase database;
    private final SQLiteStayAmenitiesPersistence stayAmenitiesPersistence;

    public SQLiteStayHistoryPersistence(SQLiteDatabase database, AmenityFactory amenityFactory) {
        this.database = database;
        this.stayAmenitiesPersistence = new SQLiteStayAmenitiesPersistence(database, amenityFactory);
    }

    public StayHistory load(String existenceNumber) {
        StayHistory stayHistory = new StayHistory();
        database.query(SELECT_STAYS_SQL, this::readStay, existenceNumber).forEach(stayHistory::addStay);
        return stayHistory;
    }

    public void deleteAll() {
        stayAmenitiesPersistence.deleteAll();
        database.update(DELETE_STAYS_SQL);
    }

    public void save(String existenceNumber, StayHistory stayHistory) {
        List<Stay> stays = stayHistory.getAll();
        for (int stayPosition = 0; stayPosition < stays.size(); stayPosition++) {
            Stay stay = stays.get(stayPosition);
            database.update(INSERT_STAY_SQL, existenceNumber, stay.getStatus(), stay.getReservedAtNight(),
                    stay.getRoomPackage(), stay.getStayDuration(), roomNumberOf(stay), stay.getFirstNight(),
                    stay.getLastNight(), stay.getRefusalReason(), stay.getTotalBilledAmount().getAmount(),
                    stay.getLastMealSatisfied(), stay.isPrivateRoom());
            stayAmenitiesPersistence.save(existenceNumber, stayPosition, stay.getAmenities());
        }
    }

    private Stay readStay(ResultSet resultSet) throws SQLException {
        Integer roomNumber = SQLiteDatabase.nullableInt(resultSet, "room_number");
        Reservation reservation = new Reservation(resultSet.getInt("reserved_at_night"),
                RoomPackage.valueOf(resultSet.getString("room_package")), resultSet.getInt("stay_duration"),
                resultSet.getBoolean("private_room"));
        return new Stay(reservation, readState(resultSet),
                roomNumber == null ? null : new RoomNumber(roomNumber),
                new Piece(resultSet.getBigDecimal("total_billed_amount")),
                SQLiteDatabase.nullableBoolean(resultSet, "last_meal_satisfied"),
                stayAmenitiesPersistence.load(resultSet.getString("traveller_existence_number"),
                        resultSet.getInt("stay_position")));
    }

    private StayState readState(ResultSet resultSet) throws SQLException {
        Integer firstNight = SQLiteDatabase.nullableInt(resultSet, "first_night");
        Integer lastNight = SQLiteDatabase.nullableInt(resultSet, "last_night");
        StayPeriod period = firstNight == null ? null : new StayPeriod(firstNight, lastNight);
        StayRefusal refusalReason = SQLiteDatabase.nullableEnum(resultSet, "refusal_reason", StayRefusal.class);
        return STATES.get(Status.valueOf(resultSet.getString("status"))).apply(period, refusalReason);
    }

    private Integer roomNumberOf(Stay stay) {
        return stay.getRoomNumber() == null ? null : stay.getRoomNumber().roomNumber();
    }
}
