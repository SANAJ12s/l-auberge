package ca.ulaval.glo4002.inn.infrastructure.sqlite.actions;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ReconfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;

public class SQLiteRoomActionsPersistence {

    private static final String SELECT_ROOM_CONFIGURATIONS_SQL = """
            SELECT position, room_number, atmosphere, gravity, temperature, room_capacity
            FROM pending_room_configurations
            """;
    private static final String SELECT_ROOM_RECONFIGURATIONS_SQL = """
            SELECT position, room_number, atmosphere, gravity, temperature, room_capacity
            FROM pending_room_reconfigurations
            """;
    private static final String SELECT_STAY_REQUESTS_SQL = """
            SELECT position, existence_number, traveller_name, species, mass_kg, home_dimension, room_package, nights
            FROM pending_stay_requests
            """;
    private static final String DELETE_ROOM_CONFIGURATIONS_SQL = "DELETE FROM pending_room_configurations";
    private static final String DELETE_ROOM_RECONFIGURATIONS_SQL = "DELETE FROM pending_room_reconfigurations";
    private static final String DELETE_STAY_REQUESTS_SQL = "DELETE FROM pending_stay_requests";
    private static final String INSERT_ROOM_CONFIGURATION_SQL = """
            INSERT INTO pending_room_configurations (position, room_number, atmosphere, gravity, temperature,
                                                     room_capacity)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
    private static final String INSERT_ROOM_RECONFIGURATION_SQL = """
            INSERT INTO pending_room_reconfigurations (position, room_number, atmosphere, gravity, temperature,
                                                       room_capacity)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
    private static final String INSERT_STAY_REQUEST_SQL = """
            INSERT INTO pending_stay_requests (position, existence_number, traveller_name, species, mass_kg,
                                               home_dimension, room_package, nights)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private final SQLiteDatabase database;

    public SQLiteRoomActionsPersistence(SQLiteDatabase database) {
        this.database = database;
    }

    public List<Action> load() {
        return Stream.of(
                database.query(SELECT_ROOM_CONFIGURATIONS_SQL, this::readConfigureRoom),
                database.query(SELECT_ROOM_RECONFIGURATIONS_SQL, this::readReconfigureRoom),
                database.query(SELECT_STAY_REQUESTS_SQL, this::readRequestStay))
                .flatMap(List::stream)
                .sorted(Map.Entry.comparingByKey())
                .map(Map.Entry::getValue)
                .toList();
    }

    public void save(List<Action> actions) {
        database.update(DELETE_ROOM_CONFIGURATIONS_SQL);
        database.update(DELETE_ROOM_RECONFIGURATIONS_SQL);
        database.update(DELETE_STAY_REQUESTS_SQL);
        for (int position = 0; position < actions.size(); position++) {
            save(position, actions.get(position));
        }
    }

    private Map.Entry<Integer, Action> readConfigureRoom(ResultSet resultSet) throws SQLException {
        return Map.entry(resultSet.getInt("position"), new ConfigureRoomAction(readRoom(resultSet)));
    }

    private Map.Entry<Integer, Action> readReconfigureRoom(ResultSet resultSet) throws SQLException {
        return Map.entry(resultSet.getInt("position"), new ReconfigureRoomAction(readRoom(resultSet)));
    }

    private Map.Entry<Integer, Action> readRequestStay(ResultSet resultSet) throws SQLException {
        TravellerInfo travellerInfo = new TravellerInfo(
                new ExistenceNumber(resultSet.getString("existence_number")),
                resultSet.getString("traveller_name"),
                Species.valueOf(resultSet.getString("species")),
                resultSet.getInt("mass_kg"),
                HomeDimension.valueOf(resultSet.getString("home_dimension")));
        return Map.entry(resultSet.getInt("position"), new RequestStayAction(travellerInfo,
                SQLiteDatabase.nullableEnum(resultSet, "room_package", RoomPackage.class), resultSet.getInt("nights")));
    }

    private Room readRoom(ResultSet resultSet) throws SQLException {
        Ambiance ambiance = new Ambiance(Atmosphere.valueOf(resultSet.getString("atmosphere")),
                Gravity.valueOf(resultSet.getString("gravity")),
                Temperature.valueOf(resultSet.getString("temperature")));
        return new Room(new RoomNumber(resultSet.getInt("room_number")), ambiance, resultSet.getInt("room_capacity"));
    }

    private void save(int position, Action action) {
        switch (action) {
            case ConfigureRoomAction(Room room) -> {
                saveRoom(INSERT_ROOM_CONFIGURATION_SQL, position, room);
            }
            case ReconfigureRoomAction(Room room) -> {
                saveRoom(INSERT_ROOM_RECONFIGURATION_SQL, position, room);
            }
            case RequestStayAction(TravellerInfo travellerInfo, RoomPackage roomPackage, int nights) -> {
                database.update(INSERT_STAY_REQUEST_SQL, position, travellerInfo.existenceNumber().value(),
                        travellerInfo.travellerName(), travellerInfo.species(), travellerInfo.massKg(),
                        travellerInfo.homeDimension(), roomPackage, nights);
            }
            default -> throw new IllegalStateException("Unsupported room action: " + action.getClass().getSimpleName());
        }
    }

    private void saveRoom(String sql, int position, Room room) {
        Ambiance ambiance = room.getAmbiance();
        database.update(sql, position, room.getRoomNumber().roomNumber(), ambiance.atmosphere(), ambiance.gravity(),
                ambiance.temperature(), room.getRoomCapacity());
    }
}
