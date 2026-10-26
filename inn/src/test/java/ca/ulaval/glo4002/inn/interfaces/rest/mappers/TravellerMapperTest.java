package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.PresentTravellerResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class TravellerMapperTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final String A_TRAVELLER_NAME = "Aliqua";
    private static final Species A_SPECIES = Species.QUIDAM;
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);

    private final TravellerMapper mapper = new TravellerMapper(new StayMapper());
    private Traveller traveller;
    private Stay currentStay;

    @BeforeEach
    void setUp() {
        traveller = new Traveller(new ExistenceNumber(AN_EXISTENCE_NUMBER), A_TRAVELLER_NAME, A_SPECIES, 100,
                HomeDimension.SALARIA);
        currentStay = new Stay(Status.BOOKED, 1, RoomPackage.COMFORT, 3, A_ROOM_NUMBER, null);
        traveller.addStay(currentStay);
    }

    @Test
    void whenToPresentResponse_thenResponseDescribesTheTraveller() {
        PresentTravellerResponse response = mapper.toPresentResponse(List.of(traveller)).getFirst();

        assertEquals(AN_EXISTENCE_NUMBER, response.existenceNumber());
        assertEquals(A_TRAVELLER_NAME, response.travellerName());
        assertEquals(A_SPECIES.toString(), response.species());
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
}
