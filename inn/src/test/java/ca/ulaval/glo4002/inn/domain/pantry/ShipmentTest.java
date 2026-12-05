package ca.ulaval.glo4002.inn.domain.pantry;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShipmentTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 12;
    private static final int NO_QUANTITY = 0;
    private static final int A_STOCKED_NIGHT = 1;
    private static final int EXPIRATION_NIGHT = A_STOCKED_NIGHT + A_FOOD_TYPE.getShelfLifeInNights();
    private static final int LAST_SERVING_NIGHT = EXPIRATION_NIGHT - 1;

    private final Shipment shipment = new Shipment(A_QUANTITY, A_STOCKED_NIGHT);

    @Test
    void givenNightBeforeExpiration_whenDiscardIfExpiredAt_thenNothingIsDiscarded() {
        int discardedQuantity = shipment.discardIfExpiredAt(LAST_SERVING_NIGHT, A_FOOD_TYPE);

        assertEquals(NO_QUANTITY, discardedQuantity);
    }

    @Test
    void givenExpirationNight_whenDiscardIfExpiredAt_thenWholeQuantityIsDiscarded() {
        int discardedQuantity = shipment.discardIfExpiredAt(EXPIRATION_NIGHT, A_FOOD_TYPE);

        assertEquals(A_QUANTITY, discardedQuantity);
    }

    @Test
    void givenExpirationNight_whenDiscardIfExpiredAt_thenShipmentRecordsItsDiscardNight() {
        shipment.discardIfExpiredAt(EXPIRATION_NIGHT, A_FOOD_TYPE);

        assertEquals(EXPIRATION_NIGHT, shipment.getDiscardedAtNight());
    }

    @Test
    void givenDiscardedShipment_whenDiscardIfExpiredAt_thenNothingIsDiscardedAgain() {
        shipment.discardIfExpiredAt(EXPIRATION_NIGHT, A_FOOD_TYPE);

        int discardedQuantity = shipment.discardIfExpiredAt(EXPIRATION_NIGHT, A_FOOD_TYPE);

        assertEquals(NO_QUANTITY, discardedQuantity);
    }

    @Test
    void givenExpirationNight_whenExpiringQuantityAt_thenWholeQuantityIsExpiring() {
        int expiringQuantity = shipment.expiringQuantityAt(EXPIRATION_NIGHT, A_FOOD_TYPE);

        assertEquals(A_QUANTITY, expiringQuantity);
    }

    @Test
    void givenNightBeforeExpiration_whenExpiringQuantityAt_thenNothingIsExpiring() {
        int expiringQuantity = shipment.expiringQuantityAt(LAST_SERVING_NIGHT, A_FOOD_TYPE);

        assertEquals(NO_QUANTITY, expiringQuantity);
    }

    @Test
    void givenACopy_whenTakingFromTheCopy_thenTheOriginalKeepsItsQuantity() {
        Shipment copy = shipment.copy();

        copy.take(A_QUANTITY);

        assertEquals(A_QUANTITY, shipment.getQuantity());
    }
}
