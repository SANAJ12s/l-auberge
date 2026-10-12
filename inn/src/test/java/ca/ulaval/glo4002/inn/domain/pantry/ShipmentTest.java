package ca.ulaval.glo4002.inn.domain.pantry;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ShipmentTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 12;
    private static final int A_STOCKED_NIGHT = 1;
    private static final int EXPIRATION_NIGHT = A_STOCKED_NIGHT + A_FOOD_TYPE.getShelfLifeInNights();

    private final Shipment shipment = new Shipment(A_QUANTITY, A_STOCKED_NIGHT);

    @Test
    void givenDiscardedShipment_whenCheckingExpiration_thenShipmentIsNotExpiredAgain() {
        shipment.discard(EXPIRATION_NIGHT);

        assertFalse(shipment.isExpiredAt(EXPIRATION_NIGHT, A_FOOD_TYPE));
    }
}
