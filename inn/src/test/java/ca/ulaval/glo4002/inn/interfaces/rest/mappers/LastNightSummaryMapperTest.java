package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.DeparturesSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.KitchenSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ServingsSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyTypes;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyTypes;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Transformation;
import ca.ulaval.glo4002.inn.domain.travellers.TransformationOutcome;
import ca.ulaval.glo4002.inn.domain.travellers.TransformationSummary;
import ca.ulaval.glo4002.inn.interfaces.configuration.CustomJsonProvider;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.HousekeepingResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ReserveResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ShiftResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.TransformationResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LastNightSummaryMapperTest {

    private static final int A_NIGHT = 7;
    private static final StaffingPolicyTypes A_STAFFING_POLICY = StaffingPolicyTypes.HOUSEKEEPING_FIRST;
    private static final KitchenPolicyTypes A_FRESHNESS_POLICY = KitchenPolicyTypes.SERVICE_FIRST;
    private static final SpeciesType A_REQUIRED_SPECIES = SpeciesType.MENHIR;
    private static final Requirements THE_REQUIREMENTS_OF_THE_ROOMS = new Requirements(Atmosphere.STANDARD,
            Gravity.HEAVY, Temperature.COLD);
    private static final int A_ROOM_NUMBER = 4;
    private static final int SOME_OCCUPANTS = 3;
    private static final String A_HOUSEKEEPER = "Basaltazar";
    private static final FoodType A_FOOD_TYPE = FoodType.MEAT;
    private static final int A_DEMAND = 12;
    private static final String A_COOK = "Brann";
    private static final int A_CAPACITY = 10;
    private static final String A_FRESHNESS_KEEPER = "Ortie";
    private static final int A_STOCK_AT_SERVICE_TIME = 40;
    private static final String A_RESTING_EMPLOYEE = "Aquarelle";
    private static final String AN_EXHAUSTED_EMPLOYEE = "Aliqua";
    private static final HouseKeeper A_HOUSEKEEPING_ENTRY = new HouseKeeper(THE_REQUIREMENTS_OF_THE_ROOMS,
            List.of(new RoomNumber(A_ROOM_NUMBER)), SOME_OCCUPANTS, A_HOUSEKEEPER);
    private static final KitchenSummary A_RESERVE = new KitchenSummary(A_FOOD_TYPE, A_DEMAND, List.of(A_COOK),
            A_CAPACITY, A_FRESHNESS_KEEPER, A_STOCK_AT_SERVICE_TIME);
    private static final ShiftSummary A_SHIFT_SUMMARY = new ShiftSummary(A_STAFFING_POLICY, A_FRESHNESS_POLICY,
            List.of(A_HOUSEKEEPING_ENTRY), List.of(A_RESTING_EMPLOYEE), List.of(AN_EXHAUSTED_EMPLOYEE));
    private static final String A_METAMORPH_EXISTENCE_NUMBER = "EX-30";
    private static final String A_COPIED_EXISTENCE_NUMBER = "EX-12";
    private static final Transformation A_TRANSFORMATION = new Transformation(
            new ExistenceNumber(A_METAMORPH_EXISTENCE_NUMBER), SpeciesType.METAMORPH, A_REQUIRED_SPECIES,
            new ExistenceNumber(A_COPIED_EXISTENCE_NUMBER), new RoomNumber(1), new RoomNumber(A_ROOM_NUMBER),
            TransformationOutcome.MOVED, A_REQUIRED_SPECIES, new ExistenceNumber(A_COPIED_EXISTENCE_NUMBER));
    private static final TransformationSummary A_TRANSFORMATION_SUMMARY = new TransformationSummary(
            List.of(A_TRANSFORMATION));
    private static final LastNightSummary A_SUMMARY = summaryWith(A_TRANSFORMATION_SUMMARY);
    private static final Transformation AN_UNCHANGED_TRANSFORMATION = new Transformation(new ExistenceNumber("EX-05"),
            SpeciesType.MERFOLK, SpeciesType.MERFOLK, new ExistenceNumber("EX-08"), new RoomNumber(2),
            new RoomNumber(2), TransformationOutcome.UNCHANGED, SpeciesType.MERFOLK, new ExistenceNumber("EX-08"));
    private static final Transformation A_STAYED_TRANSFORMATION_TO_NATURAL_FORM = new Transformation(
            new ExistenceNumber("EX-41"), SpeciesType.QUIDAM, SpeciesType.METAMORPH, null, new RoomNumber(3),
            new RoomNumber(3), TransformationOutcome.STAYED, SpeciesType.METAMORPH, null);
    private static final ExistenceNumber THE_TARGETED_MODEL = new ExistenceNumber("EX-15");
    private static final ExistenceNumber THE_KEPT_MODEL = new ExistenceNumber("EX-20");
    private static final Transformation A_BLOCKED_TRANSFORMATION = new Transformation(new ExistenceNumber("EX-17"),
            SpeciesType.PYROPHORE, SpeciesType.PLANTAGENET, THE_TARGETED_MODEL, new RoomNumber(5), new RoomNumber(5),
            TransformationOutcome.BLOCKED, SpeciesType.PYROPHORE, THE_KEPT_MODEL);

    private final ObjectMapper jsonMapper = new CustomJsonProvider().getContext(Object.class);

    @Mock
    private SpeciesFactory speciesFactory;
    @InjectMocks
    private LastNightSummaryMapper mapper;

    @Test
    void whenToResponse_thenPoliciesAreMapped() {
        ShiftResponse response = toShiftResponse();

        assertEquals(A_STAFFING_POLICY.name(), response.staffingPolicy);
        assertEquals(A_FRESHNESS_POLICY.name(), response.freshnessPolicy);
    }

    @Test
    void whenToResponse_thenHousekeepingIsMapped() {
        when(speciesFactory.staffSpeciesSuitedTo(THE_REQUIREMENTS_OF_THE_ROOMS))
                .thenReturn(List.of(A_REQUIRED_SPECIES));

        HousekeepingResponse housekeeping = toShiftResponse().housekeeping.getFirst();

        assertEquals(List.of(A_REQUIRED_SPECIES.name()), housekeeping.staffSpeciesRequired);
        assertEquals(List.of(A_ROOM_NUMBER), housekeeping.roomNumbers);
        assertEquals(SOME_OCCUPANTS, housekeeping.occupants);
        assertEquals(A_HOUSEKEEPER, housekeeping.staffName);
    }

    @Test
    void whenToResponse_thenReservesAreMapped() {
        ReserveResponse reserve = toShiftResponse().reserves.getFirst();

        assertEquals(A_FOOD_TYPE.name(), reserve.foodType);
        assertEquals(A_DEMAND, reserve.demand);
        assertEquals(List.of(A_COOK), reserve.cooks);
        assertEquals(A_CAPACITY, reserve.capacity);
        assertEquals(A_FRESHNESS_KEEPER, reserve.freshnessKeeper);
        assertEquals(A_STOCK_AT_SERVICE_TIME, reserve.stockAtServiceTime);
    }

    @Test
    void whenToResponse_thenRestingEmployeesAreMapped() {
        ShiftResponse response = toShiftResponse();

        assertEquals(List.of(A_RESTING_EMPLOYEE), response.resting);
    }

    @Test
    void whenToResponse_thenExhaustedEmployeesAreMapped() {
        ShiftResponse response = toShiftResponse();

        assertEquals(List.of(AN_EXHAUSTED_EMPLOYEE), response.exhausted);
    }

    @Test
    void whenToResponse_thenTransformationsAreMapped() {
        TransformationResponse transformation = mapper.toResponse(A_SUMMARY).transformations.getFirst();

        assertEquals(new TransformationResponse(A_METAMORPH_EXISTENCE_NUMBER, "METAMORPH", A_REQUIRED_SPECIES.name(),
                A_COPIED_EXISTENCE_NUMBER, 1, A_ROOM_NUMBER, "MOVED"), transformation);
    }

    @Test
    void givenNoTransformation_whenToResponse_thenTransformationsIsAnEmptyJsonArray() throws JsonProcessingException {
        LastNightSummary summary = summaryWith(new TransformationSummary());

        JsonNode transformations = transformationsJsonOf(summary);

        assertEquals(jsonMapper.readTree("[]"), transformations);
    }

    @Test
    void givenTransformationsOfEachOutcome_whenToResponse_thenTransformationsMatchExactPayloadInDomainOrder()
            throws JsonProcessingException {
        LastNightSummary summary = summaryWith(new TransformationSummary(List.of(A_TRANSFORMATION,
                AN_UNCHANGED_TRANSFORMATION, A_STAYED_TRANSFORMATION_TO_NATURAL_FORM, A_BLOCKED_TRANSFORMATION)));

        JsonNode transformations = transformationsJsonOf(summary);

        String expectedPayload = """
                [{"existenceNumber":"EX-30","previousForm":"METAMORPH","targetForm":"MENHIR","copiedFrom":"EX-12",\
                "previousRoom":1,"newRoom":4,"outcome":"MOVED"},\
                {"existenceNumber":"EX-05","previousForm":"MERFOLK","targetForm":"MERFOLK","copiedFrom":"EX-08",\
                "previousRoom":2,"newRoom":2,"outcome":"UNCHANGED"},\
                {"existenceNumber":"EX-41","previousForm":"QUIDAM","targetForm":"METAMORPH","copiedFrom":null,\
                "previousRoom":3,"newRoom":3,"outcome":"STAYED"},\
                {"existenceNumber":"EX-17","previousForm":"PYROPHORE","targetForm":"PLANTAGENET","copiedFrom":"EX-15",\
                "previousRoom":5,"newRoom":5,"outcome":"BLOCKED"}]""";
        assertEquals(jsonMapper.readTree(expectedPayload), transformations);
    }

    private ShiftResponse toShiftResponse() {
        return mapper.toResponse(A_SUMMARY).shift;
    }

    private JsonNode transformationsJsonOf(LastNightSummary summary) throws JsonProcessingException {
        String response = jsonMapper.writeValueAsString(mapper.toResponse(summary));
        return jsonMapper.readTree(response).get("transformations");
    }

    private static LastNightSummary summaryWith(TransformationSummary transformations) {
        return new LastNightSummary(A_NIGHT, new ServingsSummary(), new DeparturesSummary(), A_SHIFT_SUMMARY,
                List.of(A_RESERVE), transformations);
    }
}
