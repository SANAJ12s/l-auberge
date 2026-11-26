package ca.ulaval.glo4002.inn.interfaces.rest;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ca.ulaval.glo4002.inn.application.AmenityService;
import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.nightLog.ConsulateGateway;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyFactory;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyTypes;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;
import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityFactory;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteInnRepository;
import ca.ulaval.glo4002.inn.interfaces.configuration.CustomJsonProvider;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.AmenityRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.AmenityMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class AmenityRejectionsFlowTest {

    private static final String DATABASE_FILE_NAME = "inn.db";
    private static final SpeciesFactory SPECIES_FACTORY = new SpeciesFactory(new DietFactory());
    private static final NonMetamorphableSpecies A_ROOMABLE_SPECIES = SPECIES_FACTORY.createStaffSpecies("QUIDAM");
    private static final NonMetamorphableSpecies AN_UNROOMABLE_SPECIES = SPECIES_FACTORY.createStaffSpecies("MERFOLK");
    private static final Requirements THE_ROOMABLE_SPECIES_REQUIREMENTS = new Requirements(Atmosphere.STANDARD,
            Gravity.NORMAL, Temperature.TEMPERATE);
    private static final int A_ROOM_NUMBER = 101;
    private static final int A_ROOM_CAPACITY = 2;
    private static final int A_MASS_KG = 70;
    private static final int A_LOT_OF_FOOD = 500;
    private static final int DELIVERY_ON_FIRST_STAY_NIGHT = 2;
    private static final int ONE_NIGHT = 1;
    private static final int SEVERAL_NIGHTS = 4;

    private static final String AN_UNKNOWN_EXISTENCE_NUMBER = "EX-9999-Z";
    private static final TravellerInfo AN_ACTIVE_TRAVELLER = aTraveller("EX-1000-A", "Actia", A_ROOMABLE_SPECIES);
    private static final TravellerInfo AN_ENDED_TRAVELLER = aTraveller("EX-2000-E", "Endora", A_ROOMABLE_SPECIES);
    private static final TravellerInfo A_REFUSED_TRAVELLER = aTraveller("EX-3000-R", "Refia", AN_UNROOMABLE_SPECIES);
    private static final TravellerInfo A_PRIVATE_REFUSED_TRAVELLER = aTraveller("EX-4000-P", "Priva",
            A_ROOMABLE_SPECIES);
    private static final TravellerInfo A_BOOKED_TRAVELLER = aTraveller("EX-5000-B", "Bookia", A_ROOMABLE_SPECIES);

    private static final int NIGHT_WHEN_AMENITIES_ARE_REQUESTED = 2;
    private static final int NIGHT_WHEN_AMENITIES_ARE_EXECUTED = 3;
    private static final int LATER_EXECUTION_NIGHT = 4;

    private final ObjectMapper jsonMapper = new CustomJsonProvider().getContext(Object.class);
    private final AmenityMapper amenityMapper = new AmenityMapper(new AmenityFactory(new DietFactory()));

    @TempDir
    private Path temporaryDirectory;
    @Mock
    private ConsulateGateway consulateGateway;

    @BeforeEach
    void setUp() {
        arrange(inn -> {
            inn.configureRoom(new Room(new RoomNumber(A_ROOM_NUMBER), THE_ROOMABLE_SPECIES_REQUIREMENTS,
                    A_ROOM_CAPACITY));
            inn.hireEmployee("Pyra", SPECIES_FACTORY.createStaffSpecies("PYROPHORE"));
            inn.hireEmployee("Planta", SPECIES_FACTORY.createStaffSpecies("PLANTAGENET"));
            inn.hireEmployee("Ortie", A_ROOMABLE_SPECIES);
            inn.placeOrder(FoodType.MEAT, A_LOT_OF_FOOD, DELIVERY_ON_FIRST_STAY_NIGHT);
            inn.placeOrder(FoodType.PLANT, A_LOT_OF_FOOD, DELIVERY_ON_FIRST_STAY_NIGHT);
            inn.addRoomAction(new RequestStayAction(AN_ACTIVE_TRAVELLER, RoomPackage.COMFORT, SEVERAL_NIGHTS));
            inn.addRoomAction(new RequestStayAction(AN_ENDED_TRAVELLER, RoomPackage.COMFORT, ONE_NIGHT));
            inn.addRoomAction(new RequestStayAction(A_REFUSED_TRAVELLER, RoomPackage.COMFORT, ONE_NIGHT));
            inn.addRoomAction(new RequestStayAction(A_PRIVATE_REFUSED_TRAVELLER, RoomPackage.COMFORT, ONE_NIGHT,
                    true));
        });
        executeNight();
        executeNight();
    }

    @Test
    void givenStaysInEveryStatus_whenAmenitiesAreSubscribedAndNightIsExecuted_thenOnlyNotOngoingStaysAreRejected() {
        assertStayStatus(AN_ACTIVE_TRAVELLER, Status.ACTIVE);
        assertStayStatus(AN_ENDED_TRAVELLER, Status.ENDED);
        assertStayStatus(A_REFUSED_TRAVELLER, Status.REFUSED);
        assertStayStatus(A_PRIVATE_REFUSED_TRAVELLER, Status.REFUSED);
        assertEquals(NIGHT_WHEN_AMENITIES_ARE_REQUESTED, openInn().getCurrentNight());
        arrange(inn -> inn.addRoomAction(new RequestStayAction(A_BOOKED_TRAVELLER, RoomPackage.COMFORT,
                ONE_NIGHT)));

        subscribe(AN_UNKNOWN_EXISTENCE_NUMBER, "HALF_BOARD", null);
        subscribe(AN_ENDED_TRAVELLER.existenceNumber().value(), "SET_MENU", null);
        subscribe(AN_ACTIVE_TRAVELLER.existenceNumber().value(), "HALF_BOARD", null);
        subscribe(A_REFUSED_TRAVELLER.existenceNumber().value(), "CHOSEN_DIET", "PLANT");
        subscribe(A_BOOKED_TRAVELLER.existenceNumber().value(), "SET_MENU", null);
        assertEquals(List.of(), rejections());
        executeNight();

        assertEquals(List.of(
                rejection(AN_UNKNOWN_EXISTENCE_NUMBER, "HALF_BOARD", NIGHT_WHEN_AMENITIES_ARE_EXECUTED),
                rejection(AN_ENDED_TRAVELLER.existenceNumber().value(), "SET_MENU",
                        NIGHT_WHEN_AMENITIES_ARE_EXECUTED),
                rejection(A_REFUSED_TRAVELLER.existenceNumber().value(), "CHOSEN_DIET",
                        NIGHT_WHEN_AMENITIES_ARE_EXECUTED)),
                rejections());
    }

    @Test
    void givenAcceptedSubscriptions_whenNightIsExecuted_thenBookedAndActiveStaysHoldTheirAmenity() {
        arrange(inn -> inn.addRoomAction(new RequestStayAction(A_BOOKED_TRAVELLER, RoomPackage.COMFORT,
                ONE_NIGHT)));
        subscribe(AN_ACTIVE_TRAVELLER.existenceNumber().value(), "HALF_BOARD", null);
        subscribe(A_BOOKED_TRAVELLER.existenceNumber().value(), "SET_MENU", null);

        executeNight();

        assertEquals(List.of(AmenityType.HALF_BOARD), amenityTypesOfLastStay(AN_ACTIVE_TRAVELLER));
        assertEquals(List.of(AmenityType.SET_MENU), amenityTypesOfLastStay(A_BOOKED_TRAVELLER));
        assertEquals(List.of(), rejections());
    }

    @Test
    void givenRejectedSubscriptions_whenNightIsExecuted_thenRejectedStaysAreLeftUntouched() {
        Stay endedStayBefore = lastStayOf(openInn(), AN_ENDED_TRAVELLER);
        Stay refusedStayBefore = lastStayOf(openInn(), A_REFUSED_TRAVELLER);
        subscribe(AN_UNKNOWN_EXISTENCE_NUMBER, "SET_MENU", null);
        subscribe(AN_ENDED_TRAVELLER.existenceNumber().value(), "HALF_BOARD", null);
        subscribe(A_REFUSED_TRAVELLER.existenceNumber().value(), "CHOSEN_DIET", "MEAT");

        executeNight();

        Inn inn = openInn();
        assertSameStay(endedStayBefore, lastStayOf(inn, AN_ENDED_TRAVELLER));
        assertSameStay(refusedStayBefore, lastStayOf(inn, A_REFUSED_TRAVELLER));
        assertEquals(1, inn.getTraveller(AN_ENDED_TRAVELLER.existenceNumber()).getStayHistory().getAll().size());
        assertEquals(1, inn.getTraveller(A_REFUSED_TRAVELLER.existenceNumber()).getStayHistory().getAll().size());
        assertThrows(TravellerNotFoundException.class,
                () -> inn.getTraveller(new ExistenceNumber(AN_UNKNOWN_EXISTENCE_NUMBER)));
    }

    @Test
    void givenARefusedPrivateBooking_whenRejectedAmenitiesAreShown_thenTheBookingRefusalIsNotListed() {
        executeNight();

        assertTrue(openInn().getTraveller(A_PRIVATE_REFUSED_TRAVELLER.existenceNumber())
                .getStayHistory()
                .getAll()
                .getLast()
                .isPrivateRoom());
        assertEquals(List.of(), rejections());
    }

    @Test
    void givenRejectionsOverSeveralNights_whenTheRepositoryIsReopened_thenRejectionsAndTheirOrderArePreserved() {
        subscribe(A_REFUSED_TRAVELLER.existenceNumber().value(), "SET_MENU", null);
        subscribe(AN_UNKNOWN_EXISTENCE_NUMBER, "CHOSEN_DIET", "OMNIVORE");
        executeNight();
        subscribe(AN_ENDED_TRAVELLER.existenceNumber().value(), "HALF_BOARD", null);
        subscribe(A_REFUSED_TRAVELLER.existenceNumber().value(), "CHOSEN_DIET", "MINERAL");
        executeNight();

        List<JsonNode> expected = List.of(
                rejection(A_REFUSED_TRAVELLER.existenceNumber().value(), "SET_MENU",
                        NIGHT_WHEN_AMENITIES_ARE_EXECUTED),
                rejection(AN_UNKNOWN_EXISTENCE_NUMBER, "CHOSEN_DIET", NIGHT_WHEN_AMENITIES_ARE_EXECUTED),
                rejection(AN_ENDED_TRAVELLER.existenceNumber().value(), "HALF_BOARD", LATER_EXECUTION_NIGHT),
                rejection(A_REFUSED_TRAVELLER.existenceNumber().value(), "CHOSEN_DIET", LATER_EXECUTION_NIGHT));
        assertEquals(expected, rejections());
        assertEquals(expected, rejections());
    }

    private static TravellerInfo aTraveller(String existenceNumber, String name, NonMetamorphableSpecies species) {
        return new TravellerInfo(new ExistenceNumber(existenceNumber), name, species, A_MASS_KG,
                HomeDimension.SALARIA);
    }

    private InnRepository reopenRepository() {
        return new SQLiteInnRepository(temporaryDirectory.resolve(DATABASE_FILE_NAME));
    }

    private Inn openInn() {
        return reopenRepository().getInn();
    }

    private void arrange(Consumer<Inn> arrangement) {
        InnRepository repository = reopenRepository();
        Inn inn = repository.getInn();
        arrangement.accept(inn);
        repository.save(inn);
    }

    private void subscribe(String existenceNumber, String amenity, String diet) {
        StayAmenityResource resource = new StayAmenityResource(new AmenityService(reopenRepository()),
                amenityMapper);

        Response response = resource.subscribeAmenity(existenceNumber, new AmenityRequest(amenity, diet));

        assertEquals(Response.Status.ACCEPTED.getStatusCode(), response.getStatus());
    }

    private void executeNight() {
        new InnService(reopenRepository(), consulateGateway, new StaffingPolicyFactory())
                .executeNight(StaffingPolicyTypes.KITCHEN_FIRST);
    }

    private List<JsonNode> rejections() {
        AmenityResource resource = new AmenityResource(
                new InnService(reopenRepository(), consulateGateway, new StaffingPolicyFactory()), amenityMapper);

        Response response = resource.showRejectedAmenities();

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        return jsonMapper.convertValue(response.getEntity(), new TypeReference<List<JsonNode>>() {
        });
    }

    private JsonNode rejection(String existenceNumber, String amenity, int night) {
        return jsonMapper.createObjectNode()
                .put("existenceNumber", existenceNumber)
                .put("amenity", amenity)
                .put("rejectedAtNight", night)
                .put("reason", "STAY_NOT_ONGOING");
    }

    private void assertStayStatus(TravellerInfo traveller, Status expectedStatus) {
        assertEquals(expectedStatus, lastStayOf(openInn(), traveller).getStatus());
    }

    private List<AmenityType> amenityTypesOfLastStay(TravellerInfo traveller) {
        return lastStayOf(openInn(), traveller).getAmenities().stream().map(Amenity::type).toList();
    }

    private static Stay lastStayOf(Inn inn, TravellerInfo traveller) {
        return inn.getTraveller(traveller.existenceNumber()).getStayHistory().getAll().getLast();
    }

    private static void assertSameStay(Stay expected, Stay actual) {
        assertEquals(expected.getStatus(), actual.getStatus());
        assertEquals(expected.getFirstNight(), actual.getFirstNight());
        assertEquals(expected.getLastNight(), actual.getLastNight());
        assertEquals(expected.getRefusalReason(), actual.getRefusalReason());
        assertEquals(expected.getTotalBilledAmount(), actual.getTotalBilledAmount());
        assertEquals(List.of(), actual.getAmenities());
    }
}
