package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.species.Menhir;
import ca.ulaval.glo4002.inn.domain.species.Merfolk;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.TransformationSummary;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Reservation;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.PresentTravellerResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TravellerMapperTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final String A_TRAVELLER_NAME = "Aliqua";
    private static final SpeciesType A_SPECIES_TYPE = SpeciesType.QUIDAM;
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final ExistenceNumber A_COPIED_EXISTENCE_NUMBER = new ExistenceNumber("EX-12");
    private static final ExistenceNumber THE_KEPT_MODEL = new ExistenceNumber("EX-20");
    private static final ExistenceNumber THE_TARGETED_MODEL = new ExistenceNumber("EX-15");
    private static final RoomNumber NO_NEW_ROOM = null;

    @Mock
    private StayMapper stayMapper;
    @Mock
    private Species species;
    @InjectMocks
    private TravellerMapper mapper;
    private Traveller traveller;
    private Stay currentStay;
    private TransformationSummary metamorphoses;

    @BeforeEach
    void setUp() {
        when(species.type()).thenReturn(A_SPECIES_TYPE);
        traveller = new Traveller(new ExistenceNumber(AN_EXISTENCE_NUMBER), A_TRAVELLER_NAME, species, 100,
                HomeDimension.SALARIA);
        currentStay = Stay.booked(new Reservation(1, RoomPackage.COMFORT, 3, false), A_ROOM_NUMBER);
        traveller.addStay(currentStay);
        metamorphoses = new TransformationSummary();
    }

    @Test
    void whenToPresentResponse_thenResponseDescribesTheTraveller() {
        PresentTravellerResponse response = mapper.toPresentResponse(List.of(traveller), metamorphoses).getFirst();

        assertEquals(AN_EXISTENCE_NUMBER, response.existenceNumber());
        assertEquals(A_TRAVELLER_NAME, response.travellerName());
        assertEquals(A_SPECIES_TYPE.name(), response.species());
        assertEquals(A_ROOM_NUMBER.roomNumber(), response.roomNumber());
    }

    @Test
    void givenNoMealRecorded_whenToPresentResponse_thenLastMealSatisfiedIsNull() {
        PresentTravellerResponse response = mapper.toPresentResponse(List.of(traveller), metamorphoses).getFirst();

        assertNull(response.lastMealSatisfied());
    }

    @Test
    void givenMealRecorded_whenToPresentResponse_thenLastMealSatisfiedIsMapped() {
        currentStay.recordMeal(false);

        PresentTravellerResponse response = mapper.toPresentResponse(List.of(traveller), metamorphoses).getFirst();

        assertFalse(response.lastMealSatisfied());
    }

    @Test
    void givenNoMetamorphosisRecorded_whenToPresentResponse_thenCurrentFormAndCopiedFromAreNull() {
        PresentTravellerResponse response = mapper.toPresentResponse(List.of(traveller), metamorphoses).getFirst();

        assertNull(response.currentForm());
        assertNull(response.copiedFrom());
    }

    @Test
    void givenAMetamorphosisRecorded_whenToPresentResponse_thenResultingFormAndCopiedFromAreMapped() {
        Metamorph metamorph = new Metamorph();
        metamorph.imitate(new Menhir(), A_COPIED_EXISTENCE_NUMBER);
        metamorphoses.record(traveller.getExistenceNumber(), SpeciesType.METAMORPH, SpeciesType.MENHIR,
                A_COPIED_EXISTENCE_NUMBER, A_ROOM_NUMBER, A_ROOM_NUMBER, metamorph);

        PresentTravellerResponse response = mapper.toPresentResponse(List.of(traveller), metamorphoses).getFirst();

        assertEquals(SpeciesType.MENHIR.name(), response.currentForm());
        assertEquals(A_COPIED_EXISTENCE_NUMBER.value(), response.copiedFrom());
    }

    @Test
    void givenAMetamorphInItsNaturalForm_whenToPresentResponse_thenSpeciesAndCurrentFormAreMetamorph() {
        when(species.type()).thenReturn(SpeciesType.METAMORPH);
        metamorphoses.record(traveller.getExistenceNumber(), SpeciesType.METAMORPH, SpeciesType.METAMORPH, null,
                A_ROOM_NUMBER, A_ROOM_NUMBER, new Metamorph());

        PresentTravellerResponse response = mapper.toPresentResponse(List.of(traveller), metamorphoses).getFirst();

        assertEquals(SpeciesType.METAMORPH.name(), response.species());
        assertEquals(SpeciesType.METAMORPH.name(), response.currentForm());
        assertNull(response.copiedFrom());
    }

    @Test
    void givenABlockedTransformation_whenToPresentResponse_thenKeptFormAndSourceAreMapped() {
        Metamorph metamorph = new Metamorph();
        metamorph.imitate(new Merfolk(), THE_KEPT_MODEL);
        metamorphoses.record(traveller.getExistenceNumber(), SpeciesType.MERFOLK, SpeciesType.MENHIR,
                THE_TARGETED_MODEL, A_ROOM_NUMBER, NO_NEW_ROOM, metamorph);

        PresentTravellerResponse response = mapper.toPresentResponse(List.of(traveller), metamorphoses).getFirst();

        assertEquals(SpeciesType.MERFOLK.name(), response.currentForm());
        assertEquals(THE_KEPT_MODEL.value(), response.copiedFrom());
    }
}
