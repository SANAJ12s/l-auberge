package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.actions.SubscribeAmenityAction;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityFactory;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.AmenityRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.AmenityRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.amenities.AmenityRejectionResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AmenityMapperTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final String ANOTHER_EXISTENCE_NUMBER = "EX-0000-X";
    private static final String AN_AMENITY = "CHOSEN_DIET";
    private static final String ANOTHER_AMENITY = "SET_MENU";
    private static final String A_DIET_NAME = "MEAT";
    private static final AmenityRequest AN_AMENITY_REQUEST = new AmenityRequest(AN_AMENITY, A_DIET_NAME);
    private static final int A_NIGHT = 2;
    private static final int A_LATER_NIGHT = 5;

    @Mock
    private AmenityFactory amenityFactory;
    @Mock
    private Amenity amenity;
    @InjectMocks
    private AmenityMapper mapper;

    @Test
    void whenToAction_thenActionCarriesTheAmenityOfTheFactory() {
        when(amenityFactory.createAmenity(AN_AMENITY, A_DIET_NAME)).thenReturn(amenity);

        SubscribeAmenityAction action = mapper.toAction(AN_EXISTENCE_NUMBER, AN_AMENITY_REQUEST);

        assertSame(amenity, action.amenity());
    }

    @Test
    void whenToAction_thenActionCarriesTheExistenceNumber() {
        SubscribeAmenityAction action = mapper.toAction(AN_EXISTENCE_NUMBER, AN_AMENITY_REQUEST);

        assertEquals(new ExistenceNumber(AN_EXISTENCE_NUMBER), action.existenceNumber());
    }

    @Test
    void givenNoRejections_whenMapped_thenReturnsEmptyList() {
        assertTrue(mapper.toResponse(new RejectedAmenities()).isEmpty());
    }

    @Test
    void givenRejections_whenMapped_thenAllFieldsAreMappedInInsertionOrder() {
        RejectedAmenities rejectedAmenities = new RejectedAmenities();
        rejectedAmenities.reject(new ExistenceNumber(AN_EXISTENCE_NUMBER), AmenityType.CHOSEN_DIET, A_NIGHT,
                AmenityRefusal.STAY_NOT_ONGOING);
        rejectedAmenities.reject(new ExistenceNumber(ANOTHER_EXISTENCE_NUMBER), AmenityType.SET_MENU, A_LATER_NIGHT,
                AmenityRefusal.STAY_NOT_ONGOING);

        List<AmenityRejectionResponse> responses = mapper.toResponse(rejectedAmenities);

        assertEquals(List.of(
                new AmenityRejectionResponse(AN_EXISTENCE_NUMBER, AN_AMENITY, A_NIGHT, "STAY_NOT_ONGOING"),
                new AmenityRejectionResponse(ANOTHER_EXISTENCE_NUMBER, ANOTHER_AMENITY, A_LATER_NIGHT,
                        "STAY_NOT_ONGOING")),
                responses);
    }
}
