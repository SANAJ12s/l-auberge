package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.AmenityRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.amenities.AmenityRejectionResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AmenityMapperTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final String ANOTHER_EXISTENCE_NUMBER = "EX-0000-X";
    private static final String AN_AMENITY = "CHOSEN_DIET";
    private static final String ANOTHER_AMENITY = "SET_MENU";
    private static final int A_NIGHT = 2;
    private static final int A_LATER_NIGHT = 5;

    private final AmenityMapper mapper = new AmenityMapper();

    @Test
    void givenNoRejections_whenMapped_thenReturnsEmptyList() {
        assertTrue(mapper.toResponse(new RejectedAmenities()).isEmpty());
    }

    @Test
    void givenRejections_whenMapped_thenAllFieldsAreMappedInInsertionOrder() {
        RejectedAmenities rejectedAmenities = new RejectedAmenities();
        rejectedAmenities.reject(new ExistenceNumber(AN_EXISTENCE_NUMBER), AN_AMENITY, A_NIGHT,
                AmenityRefusal.STAY_NOT_ONGOING);
        rejectedAmenities.reject(new ExistenceNumber(ANOTHER_EXISTENCE_NUMBER), ANOTHER_AMENITY, A_LATER_NIGHT,
                AmenityRefusal.STAY_NOT_ONGOING);

        List<AmenityRejectionResponse> responses = mapper.toResponse(rejectedAmenities);

        assertEquals(List.of(
                new AmenityRejectionResponse(AN_EXISTENCE_NUMBER, AN_AMENITY, A_NIGHT, "STAY_NOT_ONGOING"),
                new AmenityRejectionResponse(ANOTHER_EXISTENCE_NUMBER, ANOTHER_AMENITY, A_LATER_NIGHT,
                        "STAY_NOT_ONGOING")),
                responses);
    }
}
