package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RejectedAmenitiesTest {

    private static final ExistenceNumber AN_EXISTENCE_NUMBER = new ExistenceNumber("EX-4417-Q");
    private static final ExistenceNumber AN_UNKNOWN_EXISTENCE_NUMBER = new ExistenceNumber("EX-0000-X");
    private static final AmenityType AN_AMENITY = AmenityType.SET_MENU;
    private static final AmenityType ANOTHER_AMENITY = AmenityType.HALF_BOARD;
    private static final int A_NIGHT = 3;
    private static final int A_LATER_NIGHT = 4;

    private RejectedAmenities rejectedAmenities;

    @BeforeEach
    void setUp() {
        rejectedAmenities = new RejectedAmenities();
    }

    @Test
    void givenNoRejections_whenGetAll_thenIsEmpty() {
        assertTrue(rejectedAmenities.getAll().isEmpty());
    }

    @Test
    void givenARejection_whenGetAll_thenContainsItsInformation() {
        rejectedAmenities.reject(AN_EXISTENCE_NUMBER, AN_AMENITY, A_NIGHT, AmenityRefusal.STAY_NOT_ONGOING);

        assertEquals(List.of(new RejectedAmenity(AN_EXISTENCE_NUMBER, AN_AMENITY, A_NIGHT,
                AmenityRefusal.STAY_NOT_ONGOING)), rejectedAmenities.getAll());
    }

    @Test
    void givenMultipleRejections_whenGetAll_thenPreservesInsertionOrder() {
        rejectedAmenities.reject(AN_UNKNOWN_EXISTENCE_NUMBER, ANOTHER_AMENITY, A_LATER_NIGHT,
                AmenityRefusal.STAY_NOT_ONGOING);
        rejectedAmenities.reject(AN_EXISTENCE_NUMBER, AN_AMENITY, A_NIGHT, AmenityRefusal.STAY_NOT_ONGOING);

        List<RejectedAmenity> rejections = rejectedAmenities.getAll();

        assertEquals(AN_UNKNOWN_EXISTENCE_NUMBER, rejections.get(0).existenceNumber());
        assertEquals(AN_EXISTENCE_NUMBER, rejections.get(1).existenceNumber());
    }

    @Test
    void givenACopy_whenRejectingInTheCopy_thenTheOriginalHasNoRejection() {
        RejectedAmenities copy = rejectedAmenities.copy();

        copy.reject(AN_EXISTENCE_NUMBER, AN_AMENITY, A_NIGHT, AmenityRefusal.STAY_NOT_ONGOING);

        assertTrue(rejectedAmenities.getAll().isEmpty());
    }
}
