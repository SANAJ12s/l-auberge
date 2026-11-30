package ca.ulaval.glo4002.inn.domain;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.PlaceOrderAction;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.species.StaffSpecies;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.KitchenFirstStrategy;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;
import ca.ulaval.glo4002.inn.domain.travellers.actions.SubscribeAmenityAction;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;
import ca.ulaval.glo4002.inn.domain.travellers.diet.OmnivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.ChosenDietAmenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.HalfBoardAmenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.SetMenuAmenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;

import static ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.AmenityRefusal.STAY_NOT_ONGOING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;

public abstract class InnRepositoryTest {

    private static final int A_QUANTITY = 12;
    private static final int A_DELIVERY_DELAY = 2;
    private static final int NO_DELIVERY_DELAY = 0;
    private static final String A_SUBSCRIPTION_NAME = "Verger";
    private static final int A_PERIOD = 3;
    private static final SpeciesFactory A_SPECIES_FACTORY = new SpeciesFactory(new DietFactory());
    private static final Species A_SPECIES = A_SPECIES_FACTORY.createSpecies("QUIDAM");
    private static final StaffSpecies A_STAFF_SPECIES = A_SPECIES_FACTORY.createStaffSpecies("QUIDAM");
    private static final Requirements THE_REQUIREMENTS_OF_THE_SPECIES = new Requirements(Atmosphere.STANDARD,
            Gravity.NORMAL, Temperature.TEMPERATE);
    private static final Species ANOTHER_SPECIES = A_SPECIES_FACTORY.createSpecies("MERFOLK");
    private static final StaffSpecies ANOTHER_STAFF_SPECIES = A_SPECIES_FACTORY.createStaffSpecies("MERFOLK");
    private static final Requirements THE_REQUIREMENTS_OF_THE_OTHER_SPECIES = new Requirements(Atmosphere.HUMID,
            Gravity.LIGHT, Temperature.COLD);
    private static final int A_ROOM_NUMBER = 101;
    private static final int ANOTHER_ROOM_NUMBER = 102;
    private static final int A_ROOM_CAPACITY = 2;
    private static final int A_MASS_KG = 70;
    private static final TravellerInfo A_TRAVELLER_INFO = new TravellerInfo(new ExistenceNumber("EX-4417-Q"),
            "Aliqua", A_SPECIES, A_MASS_KG, HomeDimension.SALARIA);
    private static final TravellerInfo ANOTHER_TRAVELLER_INFO = new TravellerInfo(new ExistenceNumber("EX-1234-O"),
            "Ondine", ANOTHER_SPECIES, A_MASS_KG, HomeDimension.NIMBE);
    private static final int A_STAY_DURATION = 3;
    private static final int ONE_NIGHT = 1;
    private static final int NO_FREE_PLACES = 0;
    private static final int ONE_OCCUPANT = 1;
    private static final Piece PRIVATE_COMFORT_NIGHTLY_RATE = new Piece(BigDecimal.valueOf(600));
    private static final String A_MEAT_COOK_NAME = "Pyra";
    private static final String A_PLANT_COOK_NAME = "Planta";
    private static final String A_HOUSEKEEPER_NAME = "Ortie";
    private static final String ANOTHER_EMPLOYEE_NAME = "Bran";
    private static final Set<String> NIGHT_WORKING_STATE = Set.of(
            "lastNightLog", "staff.currentShift", "travellers.departures", "travellers.servings");
    private static final ExistenceNumber AN_UNKNOWN_EXISTENCE_NUMBER = new ExistenceNumber("EX-0000-X");
    private static final AmenityType AN_AMENITY = AmenityType.HALF_BOARD;
    private static final AmenityType ANOTHER_AMENITY = AmenityType.SET_MENU;
    private static final int A_REJECTION_NIGHT = 1;
    private static final String JAVA_PACKAGE_PREFIX = "java.";
    private static final boolean PRIVATE_ROOM = true;

    private InnRepository repository;

    protected abstract InnRepository createInnRepository();

    protected abstract InnRepository reopenInnRepository();

    @BeforeEach
    void setUp() {
        repository = createInnRepository();
    }

    @Test
    void givenASavedInn_whenTheRepositoryIsReopened_thenTheSavedInnStateIsRestored() {
        Inn savedInn = aLoadedInn();
        repository.save(savedInn);

        Inn restoredInn = reopenInnRepository().getInn();

        assertSameState(savedInn, restoredInn);
    }

    @Test
    void givenPrivateBooking_whenNightRunsAfterReopen_thenRoomIsExclusiveUntilDeparture() {
        RoomNumber roomNumber = new RoomNumber(A_ROOM_NUMBER);
        TravellerInfo anotherTraveller = new TravellerInfo(ANOTHER_TRAVELLER_INFO.existenceNumber(),
                ANOTHER_TRAVELLER_INFO.travellerName(), A_SPECIES, A_MASS_KG, HomeDimension.SALARIA);
        Inn inn = repository.getInn();
        inn.configureRoom(new Room(roomNumber, THE_REQUIREMENTS_OF_THE_SPECIES, A_ROOM_CAPACITY));
        inn.addRoomAction(new RequestStayAction(A_TRAVELLER_INFO, RoomPackage.COMFORT, ONE_NIGHT, PRIVATE_ROOM));
        repository.save(inn);

        InnRepository reopenedRepository = reopenInnRepository();
        Inn innAfterRestart = reopenedRepository.getInn();
        innAfterRestart.executeNight(new KitchenFirstStrategy());
        Room bookedRoom = innAfterRestart.getRooms().getAll().getFirst();
        assertEquals(NO_FREE_PLACES, bookedRoom.getRoomFreeSpaces());
        assertEquals(ONE_OCCUPANT, bookedRoom.getOccupants().size());
        assertFalse(bookedRoom.hasPresentOccupant());
        reopenedRepository.save(innAfterRestart);

        Inn innOnDepartureNight = reopenInnRepository().getInn();
        Traveller privateTraveller = innOnDepartureNight.getTraveller(A_TRAVELLER_INFO.existenceNumber());
        innOnDepartureNight.addRoomAction(new RequestStayAction(anotherTraveller, RoomPackage.COMFORT, ONE_NIGHT));
        innOnDepartureNight.executeNight(new KitchenFirstStrategy());
        Traveller traveller = innOnDepartureNight.getTraveller(anotherTraveller.existenceNumber());
        assertEquals(StayRefusal.NO_COMPATIBLE_ROOM, traveller.getStayHistory().getAll().getLast().getRefusalReason());
        assertEquals(A_ROOM_CAPACITY, innOnDepartureNight.getRooms().getAll().getFirst().getRoomFreeSpaces());
        assertEquals(PRIVATE_COMFORT_NIGHTLY_RATE,
                privateTraveller.getStayHistory().getAll().getLast().getTotalBilledAmount());

        innOnDepartureNight.addRoomAction(new RequestStayAction(anotherTraveller, RoomPackage.COMFORT, ONE_NIGHT));
        innOnDepartureNight.executeNight(new KitchenFirstStrategy());

        assertEquals(Status.BOOKED, traveller.getStayHistory().getAll().getLast().getStatus());
        assertEquals(roomNumber, traveller.getCurrentRoomNumber());
    }

    private Inn aLoadedInn() {
        Inn inn = new Inn();
        inn.placeOrder(FoodType.PLANT, A_QUANTITY, NO_DELIVERY_DELAY);
        inn.placeOrder(FoodType.MEAT, A_QUANTITY, NO_DELIVERY_DELAY);
        inn.placeOrder(FoodType.MINERAL, A_QUANTITY, A_DELIVERY_DELAY);
        inn.subscribe(A_SUBSCRIPTION_NAME, FoodType.MEAT, A_QUANTITY, A_PERIOD);
        inn.configureRoom(new Room(new RoomNumber(A_ROOM_NUMBER), THE_REQUIREMENTS_OF_THE_SPECIES, A_ROOM_CAPACITY));
        inn.configureRoom(new Room(new RoomNumber(A_ROOM_NUMBER), THE_REQUIREMENTS_OF_THE_SPECIES, A_ROOM_CAPACITY));
        inn.requestAStay(A_TRAVELLER_INFO, RoomPackage.COMFORT, A_STAY_DURATION);
        inn.subscribeAmenity(A_TRAVELLER_INFO.existenceNumber(), new ChosenDietAmenity(new OmnivoreDiet()));
        inn.subscribeAmenity(A_TRAVELLER_INFO.existenceNumber(), new HalfBoardAmenity());
        inn.hireEmployee(A_MEAT_COOK_NAME, A_SPECIES_FACTORY.createStaffSpecies("PYROPHORE"));
        inn.hireEmployee(A_PLANT_COOK_NAME, A_SPECIES_FACTORY.createStaffSpecies("PLANTAGENET"));
        inn.hireEmployee(A_HOUSEKEEPER_NAME, A_STAFF_SPECIES);
        inn.executeNight(new KitchenFirstStrategy());
        inn.addFoodAction(new PlaceOrderAction(FoodType.MINERAL, A_QUANTITY, A_DELIVERY_DELAY));
        inn.addFoodAction(new CancelSubscriptionAction(A_SUBSCRIPTION_NAME));
        inn.addRoomAction(new ConfigureRoomAction(new Room(new RoomNumber(ANOTHER_ROOM_NUMBER),
                THE_REQUIREMENTS_OF_THE_OTHER_SPECIES, A_ROOM_CAPACITY)));
        inn.addRoomAction(new RequestStayAction(ANOTHER_TRAVELLER_INFO, RoomPackage.MODEST, A_STAY_DURATION));
        inn.addEmployeeAction(new HireEmployeeAction(ANOTHER_EMPLOYEE_NAME, ANOTHER_STAFF_SPECIES));
        inn.addAmenityAction(new SubscribeAmenityAction(ANOTHER_TRAVELLER_INFO.existenceNumber(),
                new SetMenuAmenity()));
        RejectedAmenities rejectedAmenities = inn.getRejectedAmenities();
        rejectedAmenities.reject(AN_UNKNOWN_EXISTENCE_NUMBER, ANOTHER_AMENITY, A_REJECTION_NIGHT, STAY_NOT_ONGOING);
        rejectedAmenities.reject(A_TRAVELLER_INFO.existenceNumber(), AN_AMENITY, A_REJECTION_NIGHT, STAY_NOT_ONGOING);
        return inn;
    }

    private static void assertSameState(Inn expected, Inn actual) {
        compare(expected, actual, "");
    }

    private static void compare(Object expected, Object actual, String path) {
        if (NIGHT_WORKING_STATE.contains(path)) {
            return;
        }
        if (expected == null || actual == null) {
            check(expected == actual, path, expected, actual);
        } else if (expected instanceof Map<?, ?> expectedMap && actual instanceof Map<?, ?> actualMap) {
            compareMaps(expectedMap, actualMap, path);
        } else if (expected instanceof Collection<?> expectedItems && actual instanceof Collection<?> actualItems) {
            compareCollections(expectedItems, actualItems, path);
        } else if (expected.getClass() != actual.getClass()) {
            check(false, path, expected.getClass().getName(), actual.getClass().getName());
        } else if (expected instanceof Enum<?> || expected.getClass().getName().startsWith(JAVA_PACKAGE_PREFIX)) {
            check(expected.equals(actual), path, expected, actual);
        } else {
            compareFields(expected, actual, path);
        }
    }

    private static void compareMaps(Map<?, ?> expected, Map<?, ?> actual, String path) {
        check(expected.size() == actual.size(), path + ".size()", expected.size(), actual.size());
        for (Map.Entry<?, ?> entry : expected.entrySet()) {
            String entryPath = path + "[" + entry.getKey() + "]";
            check(actual.containsKey(entry.getKey()), entryPath, entry.getValue(), null);
            compare(entry.getValue(), actual.get(entry.getKey()), entryPath);
        }
    }

    private static void compareCollections(Collection<?> expected, Collection<?> actual, String path) {
        check(expected.size() == actual.size(), path + ".size()", expected.size(), actual.size());
        Iterator<?> actualItems = actual.iterator();
        int index = 0;
        for (Object expectedItem : expected) {
            compare(expectedItem, actualItems.next(), path + "[" + index + "]");
            index++;
        }
    }

    private static void compareFields(Object expected, Object actual, String path) {
        for (Class<?> type = expected.getClass(); type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                field.setAccessible(true);
                String fieldPath = path.isEmpty() ? field.getName() : path + "." + field.getName();
                compare(valueOf(field, expected), valueOf(field, actual), fieldPath);
            }
        }
    }

    private static Object valueOf(Field field, Object owner) {
        try {
            return field.get(owner);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Unable to read field " + field.getName(), exception);
        }
    }

    private static void check(boolean condition, String path, Object expected, Object actual) {
        if (!condition) {
            fail(path + ": expected <" + expected + "> but was <" + actual + ">");
        }
    }
}
