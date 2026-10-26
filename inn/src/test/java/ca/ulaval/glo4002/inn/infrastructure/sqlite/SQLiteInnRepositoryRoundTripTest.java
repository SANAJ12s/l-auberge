package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.pantry.FoodReserve;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Shipment;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionStatus;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomCapacity;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRoom;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerMassKg;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerName;
import ca.ulaval.glo4002.inn.domain.travellers.stays.FirstNight;
import ca.ulaval.glo4002.inn.domain.travellers.stays.LastNight;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RefusalReason;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLiteInnRepositoryRoundTripTest {

    private static final String DATABASE_FILE_NAME = "inn.db";
    private static final int FIRST_NIGHT = 0;
    private static final int NIGHT_AFTER_ONE_EXECUTION = 1;
    private static final RoomNumber ROOM_NUMBER_7 = new RoomNumber(7);
    private static final Ambiance A_QUIDAM_AMBIANCE = new Ambiance(Atmosphere.STANDARD, Gravity.NORMAL,
            Temperature.TEMPERATE);
    private static final RoomCapacity TWO_PLACES = new RoomCapacity(2);
    private static final ExistanceNumber QUIDAM_EXISTANCE_NUMBER = new ExistanceNumber("EX-4417-Q");
    private static final TravellerName QUIDAM_NAME = new TravellerName("Aliqua");
    private static final ExistanceNumber ONDIN_EXISTANCE_NUMBER = new ExistanceNumber("EX-0001-O");
    private static final TravellerName ONDIN_NAME = new TravellerName("Nereis");
    private static final TravellerMassKg A_MASS = new TravellerMassKg(100);
    private static final int THREE_NIGHTS = 3;
    private static final FirstNight FIRST_NIGHT_OF_STAY = new FirstNight(1);
    private static final LastNight LAST_NIGHT_OF_STAY = new LastNight(3);
    private static final int A_QUANTITY = 12;
    private static final int ANOTHER_QUANTITY = 10;
    private static final int ONE_NIGHT_DELAY = 1;
    private static final int TWO_NIGHTS_DELAY = 2;
    private static final int DELIVERY_NIGHT_OF_PENDING_ORDER = FIRST_NIGHT + TWO_NIGHTS_DELAY;
    private static final String A_SUBSCRIPTION_NAME = "Verger";
    private static final int A_PERIOD = 2;
    private static final Integer NEXT_DELIVERY_NIGHT = FIRST_NIGHT + A_PERIOD;

    @TempDir
    private Path temporaryDirectory;

    private InnRepository repository;
    private Inn inn;

    @BeforeEach
    void setUp() {
        repository = SQLiteInnRepositoryFactory.create(databasePath());
        inn = repository.getInn();
    }

    @Test
    void givenNewDatabase_whenCreate_thenDatabaseFileExists() {
        assertTrue(Files.exists(databasePath()));
    }

    @Test
    void givenNewDatabase_whenGetInn_thenCurrentNightIsZero() {
        assertEquals(FIRST_NIGHT, inn.getCurrentNight());
    }

    @Test
    void givenExecutedNight_whenReloaded_thenCurrentNightIsRestored() {
        inn.executeNight();

        Inn reloaded = reload();

        assertEquals(NIGHT_AFTER_ONE_EXECUTION, reloaded.getCurrentNight());
    }

    @Test
    void givenConfiguredRoom_whenReloaded_thenRoomHasItsNumberAmbianceAndCapacity() {
        inn.configureRoom(aRoom());

        Room room = reload().getRooms().get(ROOM_NUMBER_7);

        assertEquals(A_QUIDAM_AMBIANCE, room.getAmbiance());
        assertEquals(TWO_PLACES, room.getRoomCapacity());
    }

    @Test
    void givenSameRoomConfiguredThreeTimesOverTwoNights_whenReloaded_thenBothRejectionsAreRestored() {
        inn.configureRoom(aRoom());
        inn.configureRoom(aRoom());
        inn.executeNight();
        inn.configureRoom(aRoom());

        Inn reloaded = reload();

        assertEquals(List.of(aRejection(FIRST_NIGHT), aRejection(NIGHT_AFTER_ONE_EXECUTION)),
                reloaded.getRejectedRooms());
    }

    @Test
    void givenStayDemanded_whenReloaded_thenRoomHasTheTravellerAsOccupant() {
        inn.configureRoom(aRoom());
        inn.demandStay(aQuidam(), RoomPackage.COMFORT, THREE_NIGHTS);

        Room room = reload().getRooms().get(ROOM_NUMBER_7);

        assertEquals(List.of(new Occupant(QUIDAM_EXISTANCE_NUMBER, QUIDAM_NAME)), room.getOccupants());
    }

    @Test
    void givenStayDemanded_whenReloaded_thenTravellerStayIsBookedInThatRoom() {
        inn.configureRoom(aRoom());
        inn.demandStay(aQuidam(), RoomPackage.COMFORT, THREE_NIGHTS);

        Stay stay = reload().getTraveller(QUIDAM_EXISTANCE_NUMBER).getStays().getFirst();

        assertEquals(Status.BOOKED, stay.getStatus());
        assertEquals(ROOM_NUMBER_7, stay.getRoomNumber());
        assertEquals(FIRST_NIGHT_OF_STAY, stay.getFirstNight());
        assertEquals(LAST_NIGHT_OF_STAY, stay.getLastNight());
    }

    @Test
    void givenStayRefusedForLackOfRoom_whenReloaded_thenStayIsRefusedWithoutRoom() {
        inn.demandStay(anOndin(), RoomPackage.COMFORT, THREE_NIGHTS);

        Stay stay = reload().getTraveller(ONDIN_EXISTANCE_NUMBER).getStays().getFirst();

        assertEquals(Status.REFUSED, stay.getStatus());
        assertEquals(RefusalReason.NO_COMPATIBLE_ROOM, stay.getRefusalReason());
        assertNull(stay.getRoomNumber());
    }

    @Test
    void givenOrderDeliveredDuringNight_whenReloaded_thenPlantReserveHasTheShipment() {
        inn.placeOrder(FoodType.PLANT, A_QUANTITY, ONE_NIGHT_DELAY);
        inn.executeNight();

        FoodReserve plantReserve = reload().getPantry().getFoodReserves().get(FoodType.PLANT);

        Shipment shipment = plantReserve.getShipments().getFirst();
        assertEquals(A_QUANTITY, plantReserve.getStockedQuantity());
        assertEquals(NIGHT_AFTER_ONE_EXECUTION, shipment.getStockedAtNight());
        assertTrue(shipment.isInStock());
    }

    @Test
    void givenPendingOrder_whenReloaded_thenOrderIsRestored() {
        inn.placeOrder(FoodType.PLANT, ANOTHER_QUANTITY, TWO_NIGHTS_DELAY);
        inn.executeNight();

        Inn reloaded = reload();

        assertEquals(List.of(new ProcessedOrder(FoodType.PLANT, ANOTHER_QUANTITY, FIRST_NIGHT,
                DELIVERY_NIGHT_OF_PENDING_ORDER)), reloaded.getOrders());
    }

    @Test
    void givenSubscription_whenReloaded_thenSubscriptionIsRestoredWithItsNextDelivery() {
        inn.subscribe(A_SUBSCRIPTION_NAME, FoodType.PLANT, A_QUANTITY, A_PERIOD);
        inn.executeNight();

        Subscription subscription = reload().getSubscriptions().getFirst();

        assertEquals(A_SUBSCRIPTION_NAME, subscription.getName());
        assertEquals(FoodType.PLANT, subscription.getFoodType());
        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());
        assertEquals(NEXT_DELIVERY_NIGHT, subscription.getNextDeliveryNight());
    }

    private Inn reload() {
        repository.save(inn);
        return SQLiteInnRepositoryFactory.create(databasePath()).getInn();
    }

    private Path databasePath() {
        return temporaryDirectory.resolve(DATABASE_FILE_NAME);
    }

    private static Room aRoom() {
        return new Room(ROOM_NUMBER_7, A_QUIDAM_AMBIANCE, TWO_PLACES);
    }

    private static Traveller aQuidam() {
        return new Traveller(QUIDAM_EXISTANCE_NUMBER, QUIDAM_NAME, Species.QUIDAM, A_MASS, HomeDimension.SALARIA);
    }

    private static Traveller anOndin() {
        return new Traveller(ONDIN_EXISTANCE_NUMBER, ONDIN_NAME, Species.ONDIN, A_MASS, HomeDimension.NIMBE);
    }

    private static RejectedRoom aRejection(int night) {
        return new RejectedRoom(ROOM_NUMBER_7, Operation.SETUP, Reason.ROOM_NUMBER_ALREADY_USED, night);
    }
}
