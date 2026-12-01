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
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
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
    private static final SpeciesType A_COPIED_FORM = SpeciesType.MENHIR;
    private static final String A_COPIED_EXISTENCE_NUMBER = "EX-12";

    @Mock
    private StayMapper stayMapper;
    @Mock
    private Species species;
    @InjectMocks
    private TravellerMapper mapper;
    private Traveller traveller;
    private Stay currentStay;

    @BeforeEach
    void setUp() {
        when(species.type()).thenReturn(A_SPECIES_TYPE);
        traveller = new Traveller(new ExistenceNumber(AN_EXISTENCE_NUMBER), A_TRAVELLER_NAME, species, 100,
                HomeDimension.SALARIA);
        currentStay = Stay.booked(new Reservation(1, RoomPackage.COMFORT, 3, false), A_ROOM_NUMBER);
        traveller.addStay(currentStay);
    }

    @Test
    void whenToPresentResponse_thenResponseDescribesTheTraveller() {
        PresentTravellerResponse response = mapper.toPresentResponse(List.of(traveller)).getFirst();

        assertEquals(AN_EXISTENCE_NUMBER, response.existenceNumber());
        assertEquals(A_TRAVELLER_NAME, response.travellerName());
        assertEquals(A_SPECIES_TYPE.name(), response.species());
        assertEquals(A_ROOM_NUMBER.roomNumber(), response.roomNumber());
    }

    @Test
    void givenNoMealRecorded_whenToPresentResponse_thenLastMealSatisfiedIsNull() {
        PresentTravellerResponse response = mapper.toPresentResponse(List.of(traveller)).getFirst();

        assertNull(response.lastMealSatisfied());
    }

    @Test
    void givenMealRecorded_whenToPresentResponse_thenLastMealSatisfiedIsMapped() {
        currentStay.recordMeal(false);

        PresentTravellerResponse response = mapper.toPresentResponse(List.of(traveller)).getFirst();

        assertFalse(response.lastMealSatisfied());
    }

    @Test
    void givenNoForm_whenToPresentResponse_thenCurrentFormAndCopiedFromAreNull() {
        PresentTravellerResponse response = mapper.toPresentResponse(List.of(traveller)).getFirst();

        assertNull(response.currentForm());
        assertNull(response.copiedFrom());
    }

    @Test
    void givenACopiedForm_whenToPresentResponse_thenCurrentFormAndCopiedFromAreMapped() {
        when(species.currentForm()).thenReturn(A_COPIED_FORM);
        when(species.copiedFrom()).thenReturn(new ExistenceNumber(A_COPIED_EXISTENCE_NUMBER));

        PresentTravellerResponse response = mapper.toPresentResponse(List.of(traveller)).getFirst();

        assertEquals(A_COPIED_FORM.name(), response.currentForm());
        assertEquals(A_COPIED_EXISTENCE_NUMBER, response.copiedFrom());
    }
}
