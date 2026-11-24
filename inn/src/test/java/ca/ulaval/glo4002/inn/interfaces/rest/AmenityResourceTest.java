package ca.ulaval.glo4002.inn.interfaces.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityFactory;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.AmenityRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;
import ca.ulaval.glo4002.inn.interfaces.configuration.CustomJsonProvider;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.AmenityMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AmenityResourceTest {

    private static final String AN_UNKNOWN_EXISTENCE_NUMBER = "EX-0000-X";
    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final int A_NIGHT = 3;
    private static final int A_LATER_NIGHT = 4;

    private final ObjectMapper jsonMapper = new CustomJsonProvider().getContext(Object.class);
    private RejectedAmenities rejectedAmenities;

    @Mock
    private InnService innService;
    @Mock
    private AmenityFactory amenityFactory;

    private AmenityResource resource;

    @BeforeEach
    void setUp() {
        rejectedAmenities = new RejectedAmenities();
        when(innService.getRejectedAmenities()).thenReturn(rejectedAmenities);
        resource = new AmenityResource(innService, new AmenityMapper(amenityFactory));
    }

    @Test
    void whenShowRejectedAmenities_thenReturnOKStatus() {
        Response response = resource.showRejectedAmenities();

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    void givenNoRejections_whenShowRejectedAmenities_thenReturnsEmptyJsonArray() throws JsonProcessingException {
        Response response = resource.showRejectedAmenities();

        assertEquals("[]", jsonMapper.writeValueAsString(response.getEntity()));
    }

    @Test
    void givenRejections_whenShowRejectedAmenities_thenReturnsExactPayloadInInsertionOrder()
            throws JsonProcessingException {
        rejectedAmenities.reject(new ExistenceNumber(AN_UNKNOWN_EXISTENCE_NUMBER), AmenityType.HALF_BOARD, A_NIGHT,
                AmenityRefusal.STAY_NOT_ONGOING);
        rejectedAmenities.reject(new ExistenceNumber(AN_EXISTENCE_NUMBER), AmenityType.SET_MENU, A_LATER_NIGHT,
                AmenityRefusal.STAY_NOT_ONGOING);

        Response response = resource.showRejectedAmenities();

        String expectedPayload = """
                [{"existenceNumber":"EX-0000-X","amenity":"HALF_BOARD","rejectedAtNight":3,\
                "reason":"STAY_NOT_ONGOING"},\
                {"existenceNumber":"EX-4417-Q","amenity":"SET_MENU","rejectedAtNight":4,\
                "reason":"STAY_NOT_ONGOING"}]""";
        assertEquals(jsonMapper.readTree(expectedPayload),
                jsonMapper.readTree(jsonMapper.writeValueAsString(response.getEntity())));
    }
}
