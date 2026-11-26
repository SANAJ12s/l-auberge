package ca.ulaval.glo4002.inn.interfaces.rest;

import java.nio.file.Path;
import java.util.List;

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

    private static final int ACCEPTED = Response.Status.ACCEPTED.getStatusCode();
    private static final int OK = Response.Status.OK.getStatusCode();
    private static final String STAY_NOT_ONGOING = "STAY_NOT_ONGOING";

    private static final String DATABASE_FILE_NAME = "inn.db";
    private static final SpeciesFactory SPECIES_FACTORY = new SpeciesFactory(new DietFactory());
    private static final Requirements ROOM_REQUIREMENTS = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL,
            Temperature.TEMPERATE);
    private static final NonMetamorphableSpecies SPECIES_COMPATIBLE_WITH_THE_ROOM = SPECIES_FACTORY
            .createStaffSpecies("QUIDAM");
    private static final NonMetamorphableSpecies SPECIES_INCOMPATIBLE_WITH_THE_ROOM = SPECIES_FACTORY
            .createStaffSpecies("MERFOLK");
    private static final int ROOM_NUMBER = 101;
    private static final int ROOM_CAPACITY = 2;
    private static final int TRAVELLER_MASS_KG = 70;
    private static final int FOOD_QUANTITY = 500;
    private static final int DELIVERY_DELAY_TO_FIRST_STAY_NIGHT = 2;
    private static final int ONE_NIGHT = 1;
    private static final int FOUR_NIGHTS = 4;

    private static final String UNKNOWN_EXISTENCE_NUMBER = "EX-9999-Z";
    private static final String ACTIVE_STAY_EXISTENCE_NUMBER = "EX-1000-A";
    private static final String ENDED_STAY_EXISTENCE_NUMBER = "EX-2000-E";
    private static final String REFUSED_STAY_EXISTENCE_NUMBER = "EX-3000-R";
    private static final String REFUSED_PRIVATE_STAY_EXISTENCE_NUMBER = "EX-4000-P";
    private static final String BOOKED_STAY_EXISTENCE_NUMBER = "EX-5000-B";

    private static final TravellerInfo TRAVELLER_WITH_ACTIVE_STAY = new TravellerInfo(
            new ExistenceNumber(ACTIVE_STAY_EXISTENCE_NUMBER), "Actia", SPECIES_COMPATIBLE_WITH_THE_ROOM,
            TRAVELLER_MASS_KG, HomeDimension.SALARIA);
    private static final TravellerInfo TRAVELLER_WITH_ENDED_STAY = new TravellerInfo(
            new ExistenceNumber(ENDED_STAY_EXISTENCE_NUMBER), "Endora", SPECIES_COMPATIBLE_WITH_THE_ROOM,
            TRAVELLER_MASS_KG, HomeDimension.SALARIA);
    private static final TravellerInfo TRAVELLER_INCOMPATIBLE_WITH_THE_ROOM = new TravellerInfo(
            new ExistenceNumber(REFUSED_STAY_EXISTENCE_NUMBER), "Refia", SPECIES_INCOMPATIBLE_WITH_THE_ROOM,
            TRAVELLER_MASS_KG, HomeDimension.SALARIA);
    private static final TravellerInfo TRAVELLER_REFUSED_A_PRIVATE_ROOM = new TravellerInfo(
            new ExistenceNumber(REFUSED_PRIVATE_STAY_EXISTENCE_NUMBER), "Priva", SPECIES_COMPATIBLE_WITH_THE_ROOM,
            TRAVELLER_MASS_KG, HomeDimension.SALARIA);
    private static final TravellerInfo TRAVELLER_WITH_BOOKED_STAY = new TravellerInfo(
            new ExistenceNumber(BOOKED_STAY_EXISTENCE_NUMBER), "Bookia", SPECIES_COMPATIBLE_WITH_THE_ROOM,
            TRAVELLER_MASS_KG, HomeDimension.SALARIA);

    private static final int NIGHT_WHEN_AMENITIES_ARE_REQUESTED = 2;
    private static final int FIRST_EXECUTION_NIGHT = 3;
    private static final int SECOND_EXECUTION_NIGHT = 4;

    private final ObjectMapper jsonMapper = new CustomJsonProvider().getContext(Object.class);
    private final AmenityMapper amenityMapper = new AmenityMapper(new AmenityFactory(new DietFactory()));

    @TempDir
    private Path temporaryDirectory;
    @Mock
    private ConsulateGateway consulateGateway;

    // After two nights: the four-night stay is active, the one-night stay
    // has ended, and both the incompatible traveller and the private room
    // request were refused.
    @BeforeEach
    void setUp() {
        InnRepository repository = openRepository();
        Inn inn = repository.getInn();
        inn.configureRoom(new Room(new RoomNumber(ROOM_NUMBER), ROOM_REQUIREMENTS, ROOM_CAPACITY));
        inn.hireEmployee("Pyra", SPECIES_FACTORY.createStaffSpecies("PYROPHORE"));
        inn.hireEmployee("Planta", SPECIES_FACTORY.createStaffSpecies("PLANTAGENET"));
        inn.hireEmployee("Ortie", SPECIES_COMPATIBLE_WITH_THE_ROOM);
        inn.placeOrder(FoodType.MEAT, FOOD_QUANTITY, DELIVERY_DELAY_TO_FIRST_STAY_NIGHT);
        inn.placeOrder(FoodType.PLANT, FOOD_QUANTITY, DELIVERY_DELAY_TO_FIRST_STAY_NIGHT);
        inn.addRoomAction(new RequestStayAction(TRAVELLER_WITH_ACTIVE_STAY, RoomPackage.COMFORT, FOUR_NIGHTS));
        inn.addRoomAction(new RequestStayAction(TRAVELLER_WITH_ENDED_STAY, RoomPackage.COMFORT, ONE_NIGHT));
        inn.addRoomAction(new RequestStayAction(TRAVELLER_INCOMPATIBLE_WITH_THE_ROOM, RoomPackage.COMFORT,
                ONE_NIGHT));
        inn.addRoomAction(new RequestStayAction(TRAVELLER_REFUSED_A_PRIVATE_ROOM, RoomPackage.COMFORT, ONE_NIGHT,
                true));
        repository.save(inn);
        executeNight();
        executeNight();
    }

    @Test
    void givenStaysNotOngoing_whenNightIsExecuted_thenSubscriptionsAreRejectedInRequestOrder() {
        // Given
        Inn innWhenRequested = openRepository().getInn();
        assertEquals(NIGHT_WHEN_AMENITIES_ARE_REQUESTED, innWhenRequested.getCurrentNight());
        assertEquals(Status.ACTIVE, lastStayOf(innWhenRequested, ACTIVE_STAY_EXISTENCE_NUMBER).getStatus());
        assertEquals(Status.ENDED, lastStayOf(innWhenRequested, ENDED_STAY_EXISTENCE_NUMBER).getStatus());
        assertEquals(Status.REFUSED, lastStayOf(innWhenRequested, REFUSED_STAY_EXISTENCE_NUMBER).getStatus());
        requestOneNightStay(TRAVELLER_WITH_BOOKED_STAY);

        // When
        Response unknownResponse = subscribe(UNKNOWN_EXISTENCE_NUMBER, "HALF_BOARD", null);
        Response endedResponse = subscribe(ENDED_STAY_EXISTENCE_NUMBER, "SET_MENU", null);
        Response activeResponse = subscribe(ACTIVE_STAY_EXISTENCE_NUMBER, "HALF_BOARD", null);
        Response refusedResponse = subscribe(REFUSED_STAY_EXISTENCE_NUMBER, "CHOSEN_DIET", "PLANT");
        Response bookedResponse = subscribe(BOOKED_STAY_EXISTENCE_NUMBER, "SET_MENU", null);
        Response rejectionsBeforeNight = showRejections();
        executeNight();
        Response rejectionsAfterNight = showRejections();

        // Then
        assertEquals(ACCEPTED, unknownResponse.getStatus());
        assertEquals(ACCEPTED, endedResponse.getStatus());
        assertEquals(ACCEPTED, activeResponse.getStatus());
        assertEquals(ACCEPTED, refusedResponse.getStatus());
        assertEquals(ACCEPTED, bookedResponse.getStatus());
        assertEquals(OK, rejectionsBeforeNight.getStatus());
        assertEquals(List.of(), jsonOf(rejectionsBeforeNight));
        assertEquals(OK, rejectionsAfterNight.getStatus());
        assertEquals(List.of(
                rejection(UNKNOWN_EXISTENCE_NUMBER, "HALF_BOARD", FIRST_EXECUTION_NIGHT),
                rejection(ENDED_STAY_EXISTENCE_NUMBER, "SET_MENU", FIRST_EXECUTION_NIGHT),
                rejection(REFUSED_STAY_EXISTENCE_NUMBER, "CHOSEN_DIET", FIRST_EXECUTION_NIGHT)),
                jsonOf(rejectionsAfterNight));
    }

    @Test
    void givenBookedAndActiveStays_whenNightIsExecuted_thenSubscriptionsAreAttachedToTheStays() {
        // Given
        requestOneNightStay(TRAVELLER_WITH_BOOKED_STAY);
        Response activeResponse = subscribe(ACTIVE_STAY_EXISTENCE_NUMBER, "HALF_BOARD", null);
        Response bookedResponse = subscribe(BOOKED_STAY_EXISTENCE_NUMBER, "SET_MENU", null);

        // When
        executeNight();

        // Then
        Inn innAfterNight = openRepository().getInn();
        Stay activeStay = lastStayOf(innAfterNight, ACTIVE_STAY_EXISTENCE_NUMBER);
        Stay bookedStay = lastStayOf(innAfterNight, BOOKED_STAY_EXISTENCE_NUMBER);
        Response rejections = showRejections();
        assertEquals(ACCEPTED, activeResponse.getStatus());
        assertEquals(ACCEPTED, bookedResponse.getStatus());
        assertEquals(Status.ACTIVE, activeStay.getStatus());
        assertEquals(Status.BOOKED, bookedStay.getStatus());
        assertEquals(List.of(AmenityType.HALF_BOARD), activeStay.getAmenities().stream().map(Amenity::type).toList());
        assertEquals(List.of(AmenityType.SET_MENU), bookedStay.getAmenities().stream().map(Amenity::type).toList());
        assertEquals(OK, rejections.getStatus());
        assertEquals(List.of(), jsonOf(rejections));
    }

    @Test
    void givenRejectedSubscriptions_whenNightIsExecuted_thenRejectedStaysAreUnchanged() {
        // Given
        Inn innBeforeNight = openRepository().getInn();
        Stay endedStayBefore = lastStayOf(innBeforeNight, ENDED_STAY_EXISTENCE_NUMBER);
        Stay refusedStayBefore = lastStayOf(innBeforeNight, REFUSED_STAY_EXISTENCE_NUMBER);
        Response unknownResponse = subscribe(UNKNOWN_EXISTENCE_NUMBER, "SET_MENU", null);
        Response endedResponse = subscribe(ENDED_STAY_EXISTENCE_NUMBER, "HALF_BOARD", null);
        Response refusedResponse = subscribe(REFUSED_STAY_EXISTENCE_NUMBER, "CHOSEN_DIET", "MEAT");

        // When
        executeNight();

        // Then
        Inn innAfterNight = openRepository().getInn();
        Stay endedStayAfter = lastStayOf(innAfterNight, ENDED_STAY_EXISTENCE_NUMBER);
        Stay refusedStayAfter = lastStayOf(innAfterNight, REFUSED_STAY_EXISTENCE_NUMBER);
        assertEquals(ACCEPTED, unknownResponse.getStatus());
        assertEquals(ACCEPTED, endedResponse.getStatus());
        assertEquals(ACCEPTED, refusedResponse.getStatus());
        assertEquals(endedStayBefore.getStatus(), endedStayAfter.getStatus());
        assertEquals(endedStayBefore.getFirstNight(), endedStayAfter.getFirstNight());
        assertEquals(endedStayBefore.getLastNight(), endedStayAfter.getLastNight());
        assertEquals(endedStayBefore.getRefusalReason(), endedStayAfter.getRefusalReason());
        assertEquals(endedStayBefore.getTotalBilledAmount(), endedStayAfter.getTotalBilledAmount());
        assertEquals(List.of(), endedStayAfter.getAmenities());
        assertEquals(refusedStayBefore.getStatus(), refusedStayAfter.getStatus());
        assertEquals(refusedStayBefore.getFirstNight(), refusedStayAfter.getFirstNight());
        assertEquals(refusedStayBefore.getLastNight(), refusedStayAfter.getLastNight());
        assertEquals(refusedStayBefore.getRefusalReason(), refusedStayAfter.getRefusalReason());
        assertEquals(refusedStayBefore.getTotalBilledAmount(), refusedStayAfter.getTotalBilledAmount());
        assertEquals(List.of(), refusedStayAfter.getAmenities());
        assertEquals(1, stayCountOf(innAfterNight, ENDED_STAY_EXISTENCE_NUMBER));
        assertEquals(1, stayCountOf(innAfterNight, REFUSED_STAY_EXISTENCE_NUMBER));
        assertThrows(TravellerNotFoundException.class,
                () -> innAfterNight.getTraveller(new ExistenceNumber(UNKNOWN_EXISTENCE_NUMBER)));
    }

    @Test
    void givenARefusedPrivateRoomBooking_whenRejectedAmenitiesAreShown_thenTheBookingRefusalIsNotListed() {
        // Given
        executeNight();

        // When
        Response rejections = showRejections();

        // Then
        Stay refusedPrivateStay = lastStayOf(openRepository().getInn(), REFUSED_PRIVATE_STAY_EXISTENCE_NUMBER);
        assertEquals(Status.REFUSED, refusedPrivateStay.getStatus());
        assertTrue(refusedPrivateStay.isPrivateRoom());
        assertEquals(OK, rejections.getStatus());
        assertEquals(List.of(), jsonOf(rejections));
    }

    @Test
    void givenRejectionsOverTwoNights_whenTheRepositoryIsReopened_thenRejectionsKeepTheirOrder() {
        // Given
        Response firstResponse = subscribe(REFUSED_STAY_EXISTENCE_NUMBER, "SET_MENU", null);
        Response secondResponse = subscribe(UNKNOWN_EXISTENCE_NUMBER, "CHOSEN_DIET", "OMNIVORE");
        executeNight();
        Response thirdResponse = subscribe(ENDED_STAY_EXISTENCE_NUMBER, "HALF_BOARD", null);
        Response fourthResponse = subscribe(REFUSED_STAY_EXISTENCE_NUMBER, "CHOSEN_DIET", "MINERAL");
        executeNight();

        // When
        Response rejections = showRejections();
        Response rejectionsAfterReopening = showRejections();

        // Then
        List<JsonNode> expectedRejections = List.of(
                rejection(REFUSED_STAY_EXISTENCE_NUMBER, "SET_MENU", FIRST_EXECUTION_NIGHT),
                rejection(UNKNOWN_EXISTENCE_NUMBER, "CHOSEN_DIET", FIRST_EXECUTION_NIGHT),
                rejection(ENDED_STAY_EXISTENCE_NUMBER, "HALF_BOARD", SECOND_EXECUTION_NIGHT),
                rejection(REFUSED_STAY_EXISTENCE_NUMBER, "CHOSEN_DIET", SECOND_EXECUTION_NIGHT));
        assertEquals(ACCEPTED, firstResponse.getStatus());
        assertEquals(ACCEPTED, secondResponse.getStatus());
        assertEquals(ACCEPTED, thirdResponse.getStatus());
        assertEquals(ACCEPTED, fourthResponse.getStatus());
        assertEquals(OK, rejections.getStatus());
        assertEquals(expectedRejections, jsonOf(rejections));
        assertEquals(OK, rejectionsAfterReopening.getStatus());
        assertEquals(expectedRejections, jsonOf(rejectionsAfterReopening));
    }

    // Each call opens a new SQLite repository on the same file,
    // like a server restart between two requests.
    private InnRepository openRepository() {
        return new SQLiteInnRepository(temporaryDirectory.resolve(DATABASE_FILE_NAME));
    }

    private void requestOneNightStay(TravellerInfo traveller) {
        InnRepository repository = openRepository();
        Inn inn = repository.getInn();
        inn.addRoomAction(new RequestStayAction(traveller, RoomPackage.COMFORT, ONE_NIGHT));
        repository.save(inn);
    }

    private Response subscribe(String existenceNumber, String amenity, String diet) {
        StayAmenityResource resource = new StayAmenityResource(new AmenityService(openRepository()), amenityMapper);
        return resource.subscribeAmenity(existenceNumber, new AmenityRequest(amenity, diet));
    }

    private void executeNight() {
        InnService innService = new InnService(openRepository(), consulateGateway, new StaffingPolicyFactory());
        innService.executeNight(StaffingPolicyTypes.KITCHEN_FIRST);
    }

    private Response showRejections() {
        InnService innService = new InnService(openRepository(), consulateGateway, new StaffingPolicyFactory());
        return new AmenityResource(innService, amenityMapper).showRejectedAmenities();
    }

    private List<JsonNode> jsonOf(Response response) {
        return jsonMapper.convertValue(response.getEntity(), new TypeReference<List<JsonNode>>() {
        });
    }

    private JsonNode rejection(String existenceNumber, String amenity, int night) {
        return jsonMapper.createObjectNode()
                .put("existenceNumber", existenceNumber)
                .put("amenity", amenity)
                .put("rejectedAtNight", night)
                .put("reason", STAY_NOT_ONGOING);
    }

    private static Stay lastStayOf(Inn inn, String existenceNumber) {
        return inn.getTraveller(new ExistenceNumber(existenceNumber)).getStayHistory().getAll().getLast();
    }

    private static int stayCountOf(Inn inn, String existenceNumber) {
        return inn.getTraveller(new ExistenceNumber(existenceNumber)).getStayHistory().getAll().size();
    }
}
