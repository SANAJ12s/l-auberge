package ca.ulaval.glo4002.inn.infrastructure.sqlite.frontDesk;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.FrontDesk;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.PlaceOrderAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.SubscribeAction;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ReconfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;
import ca.ulaval.glo4002.inn.domain.travellers.actions.SubscribeAmenityAction;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityFactory;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.ChosenDietAmenity;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;

public class SQLiteFrontDeskPersistence {

    private static final String SELECT_ORDER_PLACEMENTS_SQL = """
            SELECT position, food_type, quantity, delivery_delay
            FROM pending_order_placements
            """;
    private static final String SELECT_SUBSCRIPTIONS_SQL = """
            SELECT position, subscription_name, food_type, quantity, period
            FROM pending_subscriptions
            """;
    private static final String SELECT_SUBSCRIPTION_CANCELLATIONS_SQL = """
            SELECT position, subscription_name
            FROM pending_subscription_cancellations
            """;
    private static final String SELECT_ROOM_CONFIGURATIONS_SQL = """
            SELECT position, room_number, atmosphere, gravity, temperature, room_capacity
            FROM pending_room_configurations
            """;
    private static final String SELECT_ROOM_RECONFIGURATIONS_SQL = """
            SELECT position, room_number, atmosphere, gravity, temperature, room_capacity
            FROM pending_room_reconfigurations
            """;
    private static final String SELECT_STAY_REQUESTS_SQL = """
            SELECT position, existence_number, traveller_name, species, mass_kg, home_dimension, room_package, nights,
                   private_room
            FROM pending_stay_requests
            """;
    private static final String SELECT_EMPLOYEE_HIRINGS_SQL = """
            SELECT staff_name, species
            FROM pending_employee_hirings
            ORDER BY position
            """;
    private static final String SELECT_AMENITY_SUBSCRIPTIONS_SQL = """
            SELECT existence_number, amenity, chosen_diet
            FROM pending_amenity_subscriptions
            ORDER BY position
            """;
    private static final String DELETE_ORDER_PLACEMENTS_SQL = "DELETE FROM pending_order_placements";
    private static final String DELETE_SUBSCRIPTIONS_SQL = "DELETE FROM pending_subscriptions";
    private static final String DELETE_SUBSCRIPTION_CANCELLATIONS_SQL = "DELETE FROM pending_subscription_cancellations";
    private static final String DELETE_ROOM_CONFIGURATIONS_SQL = "DELETE FROM pending_room_configurations";
    private static final String DELETE_ROOM_RECONFIGURATIONS_SQL = "DELETE FROM pending_room_reconfigurations";
    private static final String DELETE_STAY_REQUESTS_SQL = "DELETE FROM pending_stay_requests";
    private static final String DELETE_EMPLOYEE_HIRINGS_SQL = "DELETE FROM pending_employee_hirings";
    private static final String DELETE_AMENITY_SUBSCRIPTIONS_SQL = "DELETE FROM pending_amenity_subscriptions";
    private static final String INSERT_ORDER_PLACEMENT_SQL = """
            INSERT INTO pending_order_placements (position, food_type, quantity, delivery_delay)
            VALUES (?, ?, ?, ?)
            """;
    private static final String INSERT_SUBSCRIPTION_SQL = """
            INSERT INTO pending_subscriptions (position, subscription_name, food_type, quantity, period)
            VALUES (?, ?, ?, ?, ?)
            """;
    private static final String INSERT_SUBSCRIPTION_CANCELLATION_SQL = """
            INSERT INTO pending_subscription_cancellations (position, subscription_name)
            VALUES (?, ?)
            """;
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
                                               home_dimension, room_package, nights, private_room)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String INSERT_EMPLOYEE_HIRING_SQL = """
            INSERT INTO pending_employee_hirings (position, staff_name, species)
            VALUES (?, ?, ?)
            """;
    private static final String INSERT_AMENITY_SUBSCRIPTION_SQL = """
            INSERT INTO pending_amenity_subscriptions (position, existence_number, amenity, chosen_diet)
            VALUES (?, ?, ?, ?)
            """;

    private final SQLiteDatabase database;
    private final SpeciesFactory speciesFactory;
    private final AmenityFactory amenityFactory;

    public SQLiteFrontDeskPersistence(SQLiteDatabase database, SpeciesFactory speciesFactory,
            AmenityFactory amenityFactory) {
        this.database = database;
        this.speciesFactory = speciesFactory;
        this.amenityFactory = amenityFactory;
    }

    public FrontDesk load() {
        List<Action> foodActions = byPosition(List.of(
                database.query(SELECT_ORDER_PLACEMENTS_SQL, this::readPlaceOrder),
                database.query(SELECT_SUBSCRIPTIONS_SQL, this::readSubscribe),
                database.query(SELECT_SUBSCRIPTION_CANCELLATIONS_SQL, this::readCancelSubscription)));
        List<Action> roomActions = byPosition(List.of(
                database.query(SELECT_ROOM_CONFIGURATIONS_SQL, this::readConfigureRoom),
                database.query(SELECT_ROOM_RECONFIGURATIONS_SQL, this::readReconfigureRoom),
                database.query(SELECT_STAY_REQUESTS_SQL, this::readRequestStay)));
        List<Action> employmentActions = database.query(SELECT_EMPLOYEE_HIRINGS_SQL, this::readHireEmployee);
        List<Action> amenityActions = database.query(SELECT_AMENITY_SUBSCRIPTIONS_SQL, this::readSubscribeAmenity);
        return new FrontDesk(foodActions, roomActions, employmentActions, amenityActions);
    }

    public void save(FrontDesk frontDesk) {
        database.update(DELETE_ORDER_PLACEMENTS_SQL);
        database.update(DELETE_SUBSCRIPTIONS_SQL);
        database.update(DELETE_SUBSCRIPTION_CANCELLATIONS_SQL);
        database.update(DELETE_ROOM_CONFIGURATIONS_SQL);
        database.update(DELETE_ROOM_RECONFIGURATIONS_SQL);
        database.update(DELETE_STAY_REQUESTS_SQL);
        database.update(DELETE_EMPLOYEE_HIRINGS_SQL);
        database.update(DELETE_AMENITY_SUBSCRIPTIONS_SQL);
        List<Action> foodActions = frontDesk.getFoodActions();
        for (int position = 0; position < foodActions.size(); position++) {
            saveFoodAction(position, foodActions.get(position));
        }
        List<Action> roomActions = frontDesk.getRoomActions();
        for (int position = 0; position < roomActions.size(); position++) {
            saveRoomAction(position, roomActions.get(position));
        }
        List<Action> employmentActions = frontDesk.getEmploymentActions();
        for (int position = 0; position < employmentActions.size(); position++) {
            saveEmploymentAction(position, employmentActions.get(position));
        }
        List<Action> amenityActions = frontDesk.getAmenityActions();
        for (int position = 0; position < amenityActions.size(); position++) {
            saveAmenityAction(position, amenityActions.get(position));
        }
    }

    private static List<Action> byPosition(List<List<Map.Entry<Integer, Action>>> actionsByTable) {
        return actionsByTable.stream()
                .flatMap(List::stream)
                .sorted(Map.Entry.comparingByKey())
                .map(Map.Entry::getValue)
                .toList();
    }

    private Map.Entry<Integer, Action> readPlaceOrder(ResultSet resultSet) throws SQLException {
        return Map.entry(resultSet.getInt("position"), new PlaceOrderAction(
                FoodType.valueOf(resultSet.getString("food_type")),
                resultSet.getInt("quantity"),
                resultSet.getInt("delivery_delay")));
    }

    private Map.Entry<Integer, Action> readSubscribe(ResultSet resultSet) throws SQLException {
        return Map.entry(resultSet.getInt("position"), new SubscribeAction(
                resultSet.getString("subscription_name"),
                FoodType.valueOf(resultSet.getString("food_type")),
                resultSet.getInt("quantity"),
                resultSet.getInt("period")));
    }

    private Map.Entry<Integer, Action> readCancelSubscription(ResultSet resultSet) throws SQLException {
        return Map.entry(resultSet.getInt("position"),
                new CancelSubscriptionAction(resultSet.getString("subscription_name")));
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
                speciesFactory.createSpecies(resultSet.getString("species")),
                resultSet.getInt("mass_kg"),
                HomeDimension.valueOf(resultSet.getString("home_dimension")));
        return Map.entry(resultSet.getInt("position"), new RequestStayAction(travellerInfo,
                SQLiteDatabase.nullableEnum(resultSet, "room_package", RoomPackage.class), resultSet.getInt("nights"),
                resultSet.getBoolean("private_room")));
    }

    private Room readRoom(ResultSet resultSet) throws SQLException {
        Requirements requirements = new Requirements(Atmosphere.valueOf(resultSet.getString("atmosphere")),
                Gravity.valueOf(resultSet.getString("gravity")),
                Temperature.valueOf(resultSet.getString("temperature")));
        return new Room(new RoomNumber(resultSet.getInt("room_number")), requirements,
                resultSet.getInt("room_capacity"));
    }

    private Action readHireEmployee(ResultSet resultSet) throws SQLException {
        return new HireEmployeeAction(resultSet.getString("staff_name"),
                speciesFactory.createStaffSpecies(resultSet.getString("species")));
    }

    private Action readSubscribeAmenity(ResultSet resultSet) throws SQLException {
        Amenity amenity = amenityFactory.createAmenity(
                SQLiteDatabase.nullableEnum(resultSet, "amenity", AmenityType.class),
                SQLiteDatabase.nullableEnum(resultSet, "chosen_diet", DietType.class));
        return new SubscribeAmenityAction(new ExistenceNumber(resultSet.getString("existence_number")), amenity);
    }

    private void saveFoodAction(int position, Action action) {
        switch (action) {
            case PlaceOrderAction(FoodType foodType, int quantity, int deliveryDelay) -> {
                database.update(INSERT_ORDER_PLACEMENT_SQL, position, foodType, quantity, deliveryDelay);
            }
            case SubscribeAction(String subscriptionName, FoodType foodType, int quantity, int period) -> {
                database.update(INSERT_SUBSCRIPTION_SQL, position, subscriptionName, foodType, quantity, period);
            }
            case CancelSubscriptionAction(String subscriptionName) -> {
                database.update(INSERT_SUBSCRIPTION_CANCELLATION_SQL, position, subscriptionName);
            }
            default -> throw new IllegalStateException("Unsupported food action: " + action.getClass().getSimpleName());
        }
    }

    private void saveRoomAction(int position, Action action) {
        switch (action) {
            case ConfigureRoomAction(Room room) -> {
                saveRoom(INSERT_ROOM_CONFIGURATION_SQL, position, room);
            }
            case ReconfigureRoomAction(Room room) -> {
                saveRoom(INSERT_ROOM_RECONFIGURATION_SQL, position, room);
            }
            case RequestStayAction(TravellerInfo travellerInfo, RoomPackage roomPackage, int nights, boolean privateRoom) -> {
                database.update(INSERT_STAY_REQUEST_SQL, position, travellerInfo.existenceNumber().value(),
                        travellerInfo.travellerName(), travellerInfo.species().type(), travellerInfo.massKg(),
                        travellerInfo.homeDimension(), roomPackage, nights, privateRoom);
            }
            default -> throw new IllegalStateException("Unsupported room action: " + action.getClass().getSimpleName());
        }
    }

    private void saveEmploymentAction(int position, Action action) {
        switch (action) {
            case HireEmployeeAction(String staffName, NonMetamorphableSpecies species) -> {
                database.update(INSERT_EMPLOYEE_HIRING_SQL, position, staffName, species.type());
            }
            default -> throw new IllegalStateException(
                    "Unsupported employment action: " + action.getClass().getSimpleName());
        }
    }

    private void saveAmenityAction(int position, Action action) {
        switch (action) {
            case SubscribeAmenityAction(ExistenceNumber existenceNumber, Amenity amenity) -> {
                database.update(INSERT_AMENITY_SUBSCRIPTION_SQL, position, existenceNumber.value(),
                        amenityTypeOf(amenity), chosenDietTypeOf(amenity));
            }
            default -> throw new IllegalStateException(
                    "Unsupported amenity action: " + action.getClass().getSimpleName());
        }
    }

    private AmenityType amenityTypeOf(Amenity amenity) {
        return amenity == null ? null : amenity.type();
    }

    private DietType chosenDietTypeOf(Amenity amenity) {
        return amenity instanceof ChosenDietAmenity chosenDietAmenity ? chosenDietAmenity.getChosenDietType() : null;
    }

    private void saveRoom(String sql, int position, Room room) {
        Requirements requirements = room.getAmbiance();
        database.update(sql, position, room.getRoomNumber().roomNumber(), requirements.atmosphere(),
                requirements.gravity(),
                requirements.temperature(), room.getRoomCapacity());
    }
}
