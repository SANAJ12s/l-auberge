
package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import org.junit.jupiter.api.Test;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodReserve;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.Shipment;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry.PantryItemResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry.PantryResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry.ShipmentItemResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PantryMapperTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_MAX_CAPACITY = 40;
    private static final int A_STOCKED_QUANTITY = 10;
    private static final int A_TOTAL_DISCARDED = 5;
    private static final int A_TOTAL_OVERFLOWED = 3;
    private static final int A_SHIPMENT_QUANTITY = 10;
    private static final int A_STOCKED_AT_NIGHT = 2;
    private static final int A_DISCARDED_AT_NIGHT = 4;

    private final PantryMapper mapper = new PantryMapper();

    @Test
    void whenMappingPantry_thenResponseCarriesReserveInformation() {
        FoodReserve reserve = new FoodReserve(
                A_FOOD_TYPE,
                A_MAX_CAPACITY,
                List.of(new Shipment(A_SHIPMENT_QUANTITY, A_STOCKED_AT_NIGHT)),
                A_STOCKED_QUANTITY,
                A_TOTAL_DISCARDED,
                A_TOTAL_OVERFLOWED,
                0,
                0,
                0,
                0,
                List.of(),
                null
        );

        Pantry pantry = new Pantry(
                java.util.Map.of(A_FOOD_TYPE, reserve),
                List.of(),
                List.of()
        );

        PantryResponse response = mapper.toResponse(pantry);

        assertEquals(1, response.reserves.size());

        PantryItemResponse item = response.reserves.get(0);
        assertEquals(A_FOOD_TYPE, item.foodType);
        assertEquals(A_MAX_CAPACITY, item.maxCapacity);
        assertEquals(A_STOCKED_QUANTITY, item.stockedQuantity);
        assertEquals(A_TOTAL_DISCARDED, item.totalDiscarded);
        assertEquals(A_TOTAL_OVERFLOWED, item.totalOverflowed);
    }

    @Test
    void whenMappingPantry_thenResponseCarriesShipmentInformation() {
        Shipment shipment = new Shipment(
                A_SHIPMENT_QUANTITY,
                A_STOCKED_AT_NIGHT,
                A_DISCARDED_AT_NIGHT
        );

        FoodReserve reserve = new FoodReserve(
                A_FOOD_TYPE,
                A_MAX_CAPACITY,
                List.of(shipment),
                A_STOCKED_QUANTITY,
                A_TOTAL_DISCARDED,
                A_TOTAL_OVERFLOWED,
                0,
                0,
                0,
                0,
                List.of(),
                null
        );

        Pantry pantry = new Pantry(
                java.util.Map.of(A_FOOD_TYPE, reserve),
                List.of(),
                List.of()
        );

        PantryResponse response = mapper.toResponse(pantry);

        PantryItemResponse item = response.reserves.get(0);
        assertEquals(1, item.shipments.size());

        ShipmentItemResponse shipmentResponse = item.shipments.get(0);
        assertEquals(A_SHIPMENT_QUANTITY, shipmentResponse.quantity);
        assertEquals(A_STOCKED_AT_NIGHT, shipmentResponse.stockedAtNight);
        assertEquals(A_DISCARDED_AT_NIGHT, shipmentResponse.discardedAtNight);
    }

    @Test
    void whenMappingPantryWithActiveShipment_thenDiscardedAtNightIsNull() {
        Shipment shipment = new Shipment(
                A_SHIPMENT_QUANTITY,
                A_STOCKED_AT_NIGHT
        );

        FoodReserve reserve = new FoodReserve(
                A_FOOD_TYPE,
                A_MAX_CAPACITY,
                List.of(shipment),
                A_STOCKED_QUANTITY,
                0,
                0,
                0,
                0,
                0,
                0,
                List.of(),
                null
        );

        Pantry pantry = new Pantry(
                java.util.Map.of(A_FOOD_TYPE, reserve),
                List.of(),
                List.of()
        );

        PantryResponse response = mapper.toResponse(pantry);

        ShipmentItemResponse shipmentResponse =
                response.reserves.get(0).shipments.get(0);

        assertNull(shipmentResponse.discardedAtNight);
    }

    @Test
    void whenMappingEmptyPantry_thenResponseHasNoReserves() {
        Pantry pantry = new Pantry();

        PantryResponse response = mapper.toResponse(pantry);

        assertEquals(0, response.reserves.stream()
                .mapToInt(reserve -> reserve.stockedQuantity)
                .sum());
    }
}
