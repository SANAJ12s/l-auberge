package ca.ulaval.glo4002.inn.infrastructure.sqlite.lastNightSummary;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Cause;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departure;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ReserveSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Serving;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyTypes;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyTypes;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;

public class SQLiteLastNightSummaryPersistence {

    private static final String SELECT_SUMMARY_SQL = """
            SELECT night, staffing_policy, freshness_policy
            FROM last_night_summary
            """;
    private static final String SELECT_SERVINGS_SQL = """
            SELECT existence_number, food_type, required, received
            FROM last_night_servings
            ORDER BY id
            """;
    private static final String SELECT_DEPARTURES_SQL = """
            SELECT existence_number, cause
            FROM last_night_departures
            ORDER BY id
            """;
    private static final String SELECT_HOUSEKEEPERS_SQL = """
            SELECT position, occupants, staff_name
            FROM last_night_housekeepers
            ORDER BY position
            """;
    private static final String SELECT_HOUSEKEEPER_SPECIES_SQL = """
            SELECT species
            FROM last_night_housekeeper_species
            WHERE housekeeper_position = ?
            ORDER BY id
            """;
    private static final String SELECT_HOUSEKEEPER_ROOMS_SQL = """
            SELECT room_number
            FROM last_night_housekeeper_rooms
            WHERE housekeeper_position = ?
            ORDER BY id
            """;
    private static final String SELECT_RESERVES_SQL = """
            SELECT position, food_type, demand, capacity, freshness_keeper, stock_at_service_time
            FROM last_night_reserves
            ORDER BY position
            """;
    private static final String SELECT_RESERVE_COOKS_SQL = """
            SELECT cook_name
            FROM last_night_reserve_cooks
            WHERE reserve_position = ?
            ORDER BY id
            """;
    private static final String SELECT_RESTING_EMPLOYEES_SQL = """
            SELECT staff_name
            FROM last_night_resting_employees
            ORDER BY id
            """;
    private static final String SELECT_EXHAUSTED_EMPLOYEES_SQL = """
            SELECT staff_name
            FROM last_night_exhausted_employees
            ORDER BY id
            """;
    private static final String DELETE_SUMMARY_SQL = "DELETE FROM last_night_summary";
    private static final String DELETE_SERVINGS_SQL = "DELETE FROM last_night_servings";
    private static final String DELETE_DEPARTURES_SQL = "DELETE FROM last_night_departures";
    private static final String DELETE_HOUSEKEEPERS_SQL = "DELETE FROM last_night_housekeepers";
    private static final String DELETE_HOUSEKEEPER_SPECIES_SQL = "DELETE FROM last_night_housekeeper_species";
    private static final String DELETE_HOUSEKEEPER_ROOMS_SQL = "DELETE FROM last_night_housekeeper_rooms";
    private static final String DELETE_RESERVES_SQL = "DELETE FROM last_night_reserves";
    private static final String DELETE_RESERVE_COOKS_SQL = "DELETE FROM last_night_reserve_cooks";
    private static final String DELETE_RESTING_EMPLOYEES_SQL = "DELETE FROM last_night_resting_employees";
    private static final String DELETE_EXHAUSTED_EMPLOYEES_SQL = "DELETE FROM last_night_exhausted_employees";
    private static final String INSERT_SUMMARY_SQL = """
            INSERT INTO last_night_summary (night, staffing_policy, freshness_policy)
            VALUES (?, ?, ?)
            """;
    private static final String INSERT_SERVING_SQL = """
            INSERT INTO last_night_servings (existence_number, food_type, required, received)
            VALUES (?, ?, ?, ?)
            """;
    private static final String INSERT_DEPARTURE_SQL = """
            INSERT INTO last_night_departures (existence_number, cause)
            VALUES (?, ?)
            """;
    private static final String INSERT_HOUSEKEEPER_SQL = """
            INSERT INTO last_night_housekeepers (position, occupants, staff_name)
            VALUES (?, ?, ?)
            """;
    private static final String INSERT_HOUSEKEEPER_SPECIES_SQL = """
            INSERT INTO last_night_housekeeper_species (housekeeper_position, species)
            VALUES (?, ?)
            """;
    private static final String INSERT_HOUSEKEEPER_ROOM_SQL = """
            INSERT INTO last_night_housekeeper_rooms (housekeeper_position, room_number)
            VALUES (?, ?)
            """;
    private static final String INSERT_RESERVE_SQL = """
            INSERT INTO last_night_reserves (position, food_type, demand, capacity, freshness_keeper,
                                             stock_at_service_time)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
    private static final String INSERT_RESERVE_COOK_SQL = """
            INSERT INTO last_night_reserve_cooks (reserve_position, cook_name)
            VALUES (?, ?)
            """;
    private static final String INSERT_RESTING_EMPLOYEE_SQL = """
            INSERT INTO last_night_resting_employees (staff_name)
            VALUES (?)
            """;
    private static final String INSERT_EXHAUSTED_EMPLOYEE_SQL = """
            INSERT INTO last_night_exhausted_employees (staff_name)
            VALUES (?)
            """;

    private final SQLiteDatabase database;

    public SQLiteLastNightSummaryPersistence(SQLiteDatabase database) {
        this.database = database;
    }

    public LastNightSummary load() {
        List<LastNightSummary> summaries = database.query(SELECT_SUMMARY_SQL, this::readSummary);
        return summaries.isEmpty() ? null : summaries.getFirst();
    }

    public void save(LastNightSummary summary) {
        deleteAll();
        if (summary == null) {
            return;
        }
        ShiftSummary shiftSummary = summary.shiftSummary();
        database.update(INSERT_SUMMARY_SQL, summary.night(), shiftSummary.staffingPolicy(),
                shiftSummary.freshnessPolicy());
        summary.servings().getAllServings().forEach(this::saveServing);
        summary.departures().getAllDepartures().forEach(this::saveDeparture);
        saveHouseKeepers(shiftSummary.houseKeeping());
        saveReserves(summary.reserves());
        shiftSummary.resting().forEach(staffName -> database.update(INSERT_RESTING_EMPLOYEE_SQL, staffName));
        shiftSummary.exhausted().forEach(staffName -> database.update(INSERT_EXHAUSTED_EMPLOYEE_SQL, staffName));
    }

    private void deleteAll() {
        database.update(DELETE_HOUSEKEEPER_SPECIES_SQL);
        database.update(DELETE_HOUSEKEEPER_ROOMS_SQL);
        database.update(DELETE_HOUSEKEEPERS_SQL);
        database.update(DELETE_RESERVE_COOKS_SQL);
        database.update(DELETE_RESERVES_SQL);
        database.update(DELETE_RESTING_EMPLOYEES_SQL);
        database.update(DELETE_EXHAUSTED_EMPLOYEES_SQL);
        database.update(DELETE_SERVINGS_SQL);
        database.update(DELETE_DEPARTURES_SQL);
        database.update(DELETE_SUMMARY_SQL);
    }

    private LastNightSummary readSummary(ResultSet resultSet) throws SQLException {
        Servings servings = new Servings();
        database.query(SELECT_SERVINGS_SQL, this::readServing).forEach(servings::addServing);
        Departures departures = new Departures();
        database.query(SELECT_DEPARTURES_SQL, this::readDeparture).forEach(departures::addDeparture);
        ShiftSummary shiftSummary = new ShiftSummary(
                SQLiteDatabase.nullableEnum(resultSet, "staffing_policy", StaffingPolicyTypes.class),
                SQLiteDatabase.nullableEnum(resultSet, "freshness_policy", KitchenPolicyTypes.class),
                database.query(SELECT_HOUSEKEEPERS_SQL, this::readHouseKeeper),
                database.query(SELECT_RESTING_EMPLOYEES_SQL, this::readStaffName),
                database.query(SELECT_EXHAUSTED_EMPLOYEES_SQL, this::readStaffName));
        return new LastNightSummary(resultSet.getInt("night"), servings, departures, shiftSummary,
                database.query(SELECT_RESERVES_SQL, this::readReserve));
    }

    private Serving readServing(ResultSet resultSet) throws SQLException {
        return new Serving(new ExistenceNumber(resultSet.getString("existence_number")),
                FoodType.valueOf(resultSet.getString("food_type")), resultSet.getInt("required"),
                resultSet.getInt("received"));
    }

    private Departure readDeparture(ResultSet resultSet) throws SQLException {
        return new Departure(new ExistenceNumber(resultSet.getString("existence_number")),
                Cause.valueOf(resultSet.getString("cause")));
    }

    private HouseKeeper readHouseKeeper(ResultSet resultSet) throws SQLException {
        int position = resultSet.getInt("position");
        return new HouseKeeper(
                database.query(SELECT_HOUSEKEEPER_SPECIES_SQL, this::readSpecies, position),
                database.query(SELECT_HOUSEKEEPER_ROOMS_SQL, this::readRoomNumber, position),
                resultSet.getInt("occupants"),
                resultSet.getString("staff_name"));
    }

    private Species readSpecies(ResultSet resultSet) throws SQLException {
        return Species.valueOf(resultSet.getString("species"));
    }

    private RoomNumber readRoomNumber(ResultSet resultSet) throws SQLException {
        return new RoomNumber(resultSet.getInt("room_number"));
    }

    private ReserveSummary readReserve(ResultSet resultSet) throws SQLException {
        return new ReserveSummary(
                FoodType.valueOf(resultSet.getString("food_type")),
                resultSet.getInt("demand"),
                database.query(SELECT_RESERVE_COOKS_SQL, this::readCookName, resultSet.getInt("position")),
                resultSet.getInt("capacity"),
                resultSet.getString("freshness_keeper"),
                resultSet.getInt("stock_at_service_time"));
    }

    private String readCookName(ResultSet resultSet) throws SQLException {
        return resultSet.getString("cook_name");
    }

    private String readStaffName(ResultSet resultSet) throws SQLException {
        return resultSet.getString("staff_name");
    }

    private void saveServing(Serving serving) {
        database.update(INSERT_SERVING_SQL, serving.existenceNumber().value(), serving.foodType(), serving.required(),
                serving.received());
    }

    private void saveDeparture(Departure departure) {
        database.update(INSERT_DEPARTURE_SQL, departure.existenceNumber().value(), departure.cause());
    }

    private void saveHouseKeepers(List<HouseKeeper> houseKeepers) {
        for (int position = 0; position < houseKeepers.size(); position++) {
            HouseKeeper houseKeeper = houseKeepers.get(position);
            database.update(INSERT_HOUSEKEEPER_SQL, position, houseKeeper.occupants(), houseKeeper.staffName());
            for (Species species : houseKeeper.staffSpeciesRequired()) {
                database.update(INSERT_HOUSEKEEPER_SPECIES_SQL, position, species);
            }
            for (RoomNumber roomNumber : houseKeeper.roomNumbers()) {
                database.update(INSERT_HOUSEKEEPER_ROOM_SQL, position, roomNumber.roomNumber());
            }
        }
    }

    private void saveReserves(List<ReserveSummary> reserves) {
        for (int position = 0; position < reserves.size(); position++) {
            ReserveSummary reserve = reserves.get(position);
            database.update(INSERT_RESERVE_SQL, position, reserve.foodType(), reserve.demand(), reserve.capacity(),
                    reserve.freshnessKeeper(), reserve.stockAtServiceTime());
            for (String cookName : reserve.cooks()) {
                database.update(INSERT_RESERVE_COOK_SQL, position, cookName);
            }
        }
    }
}
