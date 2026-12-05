package ca.ulaval.glo4002.inn.infrastructure.sqlite.lastNightSummary;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Cause;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departure;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.DeparturesSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.KitchenSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Serving;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ServingsSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyTypes;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyTypes;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Transformation;
import ca.ulaval.glo4002.inn.domain.travellers.TransformationOutcome;
import ca.ulaval.glo4002.inn.domain.travellers.TransformationSummary;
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
            SELECT position, atmosphere, gravity, temperature, occupants, staff_name
            FROM last_night_housekeepers
            ORDER BY position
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
    private static final String SELECT_TRANSFORMATIONS_SQL = """
            SELECT existence_number, previous_form, target_form, copied_from, previous_room, new_room, outcome,
                   resulting_form, resulting_copied_from
            FROM last_night_transformations
            ORDER BY position
            """;
    private static final String DELETE_SUMMARY_SQL = "DELETE FROM last_night_summary";
    private static final String DELETE_SERVINGS_SQL = "DELETE FROM last_night_servings";
    private static final String DELETE_DEPARTURES_SQL = "DELETE FROM last_night_departures";
    private static final String DELETE_HOUSEKEEPERS_SQL = "DELETE FROM last_night_housekeepers";
    private static final String DELETE_HOUSEKEEPER_ROOMS_SQL = "DELETE FROM last_night_housekeeper_rooms";
    private static final String DELETE_RESERVES_SQL = "DELETE FROM last_night_reserves";
    private static final String DELETE_RESERVE_COOKS_SQL = "DELETE FROM last_night_reserve_cooks";
    private static final String DELETE_RESTING_EMPLOYEES_SQL = "DELETE FROM last_night_resting_employees";
    private static final String DELETE_EXHAUSTED_EMPLOYEES_SQL = "DELETE FROM last_night_exhausted_employees";
    private static final String DELETE_TRANSFORMATIONS_SQL = "DELETE FROM last_night_transformations";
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
            INSERT INTO last_night_housekeepers (position, atmosphere, gravity, temperature, occupants, staff_name)
            VALUES (?, ?, ?, ?, ?, ?)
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
    private static final String INSERT_TRANSFORMATION_SQL = """
            INSERT INTO last_night_transformations (position, existence_number, previous_form, target_form,
                                                    copied_from, previous_room, new_room, outcome, resulting_form,
                                                    resulting_copied_from)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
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
        summary.servingsSummary().getAllServings().forEach(this::saveServing);
        summary.departuresSummary().getAllDepartures().forEach(this::saveDeparture);
        saveHouseKeepers(shiftSummary.houseKeeping());
        saveReserves(summary.reserves());
        shiftSummary.resting().forEach(staffName -> database.update(INSERT_RESTING_EMPLOYEE_SQL, staffName));
        shiftSummary.exhausted().forEach(staffName -> database.update(INSERT_EXHAUSTED_EMPLOYEE_SQL, staffName));
        saveTransformations(summary.transformations().getAll());
    }

    private void deleteAll() {
        database.update(DELETE_TRANSFORMATIONS_SQL);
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
        ServingsSummary servingsSummary = new ServingsSummary();
        database.query(SELECT_SERVINGS_SQL, this::readServing).forEach(servingsSummary::addServing);
        DeparturesSummary departuresSummary = new DeparturesSummary();
        database.query(SELECT_DEPARTURES_SQL, this::readDeparture).forEach(departuresSummary::addDeparture);
        ShiftSummary shiftSummary = new ShiftSummary(
                SQLiteDatabase.nullableEnum(resultSet, "staffing_policy", StaffingPolicyTypes.class),
                SQLiteDatabase.nullableEnum(resultSet, "freshness_policy", KitchenPolicyTypes.class),
                database.query(SELECT_HOUSEKEEPERS_SQL, this::readHouseKeeper),
                database.query(SELECT_RESTING_EMPLOYEES_SQL, this::readStaffName),
                database.query(SELECT_EXHAUSTED_EMPLOYEES_SQL, this::readStaffName));
        TransformationSummary transformations = new TransformationSummary(
                database.query(SELECT_TRANSFORMATIONS_SQL, this::readTransformation));
        return new LastNightSummary(resultSet.getInt("night"), servingsSummary, departuresSummary, shiftSummary,
                database.query(SELECT_RESERVES_SQL, this::readReserve), transformations);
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
        Requirements requirements = new Requirements(Atmosphere.valueOf(resultSet.getString("atmosphere")),
                Gravity.valueOf(resultSet.getString("gravity")),
                Temperature.valueOf(resultSet.getString("temperature")));
        return new HouseKeeper(
                requirements,
                database.query(SELECT_HOUSEKEEPER_ROOMS_SQL, this::readRoomNumber, position),
                resultSet.getInt("occupants"),
                resultSet.getString("staff_name"));
    }

    private RoomNumber readRoomNumber(ResultSet resultSet) throws SQLException {
        return new RoomNumber(resultSet.getInt("room_number"));
    }

    private KitchenSummary readReserve(ResultSet resultSet) throws SQLException {
        return new KitchenSummary(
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

    private Transformation readTransformation(ResultSet resultSet) throws SQLException {
        return new Transformation(
                new ExistenceNumber(resultSet.getString("existence_number")),
                SpeciesType.valueOf(resultSet.getString("previous_form")),
                SpeciesType.valueOf(resultSet.getString("target_form")),
                nullableExistenceNumber(resultSet, "copied_from"),
                nullableRoomNumber(resultSet, "previous_room"),
                nullableRoomNumber(resultSet, "new_room"),
                TransformationOutcome.valueOf(resultSet.getString("outcome")),
                SpeciesType.valueOf(resultSet.getString("resulting_form")),
                nullableExistenceNumber(resultSet, "resulting_copied_from"));
    }

    private ExistenceNumber nullableExistenceNumber(ResultSet resultSet, String column) throws SQLException {
        String value = resultSet.getString(column);
        return value == null ? null : new ExistenceNumber(value);
    }

    private RoomNumber nullableRoomNumber(ResultSet resultSet, String column) throws SQLException {
        Integer value = SQLiteDatabase.nullableInt(resultSet, column);
        return value == null ? null : new RoomNumber(value);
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
            Requirements requirements = houseKeeper.requirements();
            database.update(INSERT_HOUSEKEEPER_SQL, position, requirements.atmosphere(), requirements.gravity(),
                    requirements.temperature(), houseKeeper.occupants(), houseKeeper.staffName());
            for (RoomNumber roomNumber : houseKeeper.roomNumbers()) {
                database.update(INSERT_HOUSEKEEPER_ROOM_SQL, position, roomNumber.roomNumber());
            }
        }
    }

    private void saveReserves(List<KitchenSummary> reserves) {
        for (int position = 0; position < reserves.size(); position++) {
            KitchenSummary reserve = reserves.get(position);
            database.update(INSERT_RESERVE_SQL, position, reserve.foodType(), reserve.demand(), reserve.capacity(),
                    reserve.freshnessKeeper(), reserve.stockAtServiceTime());
            for (String cookName : reserve.cooks()) {
                database.update(INSERT_RESERVE_COOK_SQL, position, cookName);
            }
        }
    }

    private void saveTransformations(List<Transformation> transformations) {
        for (int position = 0; position < transformations.size(); position++) {
            Transformation transformation = transformations.get(position);
            database.update(INSERT_TRANSFORMATION_SQL, position, transformation.existenceNumber().value(),
                    transformation.previousForm(), transformation.targetForm(),
                    valueOf(transformation.copiedFrom()), numberOf(transformation.previousRoom()),
                    numberOf(transformation.newRoom()), transformation.outcome(), transformation.resultingForm(),
                    valueOf(transformation.resultingCopiedFrom()));
        }
    }

    private String valueOf(ExistenceNumber existenceNumber) {
        return existenceNumber == null ? null : existenceNumber.value();
    }

    private Integer numberOf(RoomNumber roomNumber) {
        return roomNumber == null ? null : roomNumber.roomNumber();
    }
}
