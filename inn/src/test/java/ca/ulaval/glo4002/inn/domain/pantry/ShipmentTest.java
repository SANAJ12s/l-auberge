package ca.ulaval.glo4002.inn.domain.pantry;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class ShipmentTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 12;
    private static final int A_STOCKED_NIGHT = 1;
    private static final int LAST_SERVING_NIGHT = A_STOCKED_NIGHT + A_FOOD_TYPE.getShelfLifeInNights() - 1;
    private static final int EXPIRATION_NIGHT = A_STOCKED_NIGHT + A_FOOD_TYPE.getShelfLifeInNights();

    private final Shipment shipment = new Shipment(A_QUANTITY, A_STOCKED_NIGHT);

    @Test
    void whenShipmentIsCreated_ShipmentIsInStock() {
        Assertions.assertTrue(shipment.isInStock());
        Assertions.assertNull(shipment.getDiscardedAtNight());
    }

    @Test
    void givenLastServingNight_WhenCheckingExpiration_ShipmentIsNotExpired() {
        Assertions.assertFalse(shipment.isExpiredAt(LAST_SERVING_NIGHT, A_FOOD_TYPE));
    }

    @Test
    void givenExpirationNight_WhenCheckingExpiration_ShipmentIsExpired() {
        Assertions.assertTrue(shipment.isExpiredAt(EXPIRATION_NIGHT, A_FOOD_TYPE));
    }

    @Test
    void whenShipmentIsDiscarded_ShipmentIsNoLongerInStock() {
        shipment.discard(EXPIRATION_NIGHT);

        Assertions.assertFalse(shipment.isInStock());
        Assertions.assertEquals(EXPIRATION_NIGHT, shipment.getDiscardedAtNight());
    }

    @Test
    void givenDiscardedShipment_WhenCheckingExpiration_ShipmentIsNotExpiredAgain() {
        shipment.discard(EXPIRATION_NIGHT);

        Assertions.assertFalse(shipment.isExpiredAt(EXPIRATION_NIGHT, A_FOOD_TYPE));
    }
}
