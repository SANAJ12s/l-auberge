
package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.Shipment;
import ca.ulaval.glo4002.inn.domain.pantry.kitchen.FoodReserve;
import ca.ulaval.glo4002.inn.domain.pantry.kitchen.FoodReserveShift;
import ca.ulaval.glo4002.inn.domain.pantry.kitchen.Kitchen;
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
    private static final int A_STOCK_AT_SERVICE_TIME = 0;
    private static final int A_SHIPMENT_QUANTITY = 10;
    private static final int A_STOCKED_AT_NIGHT = 2;
    private static final int A_DISCARDED_AT_NIGHT = 4;

    private final PantryMapper mapper = new PantryMapper();

    @Test
    void whenMappingPantry_thenResponseCarriesReserveInformation() {
        FoodReserve reserve = createFoodReserve(
                List.of(new Shipment(A_SHIPMENT_QUANTITY, A_STOCKED_AT_NIGHT)),
                A_STOCKED_QUANTITY,
                A_TOTAL_DISCARDED,
                A_TOTAL_OVERFLOWED
        );

        Pantry pantry = createPantry(reserve);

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

        FoodReserve reserve = createFoodReserve(
                List.of(shipment),
                A_STOCKED_QUANTITY,
                A_TOTAL_DISCARDED,
                A_TOTAL_OVERFLOWED
        );

        Pantry pantry = createPantry(reserve);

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

        FoodReserve reserve = createFoodReserve(
                List.of(shipment),
                A_STOCKED_QUANTITY,
                0,
                0
        );

        Pantry pantry = createPantry(reserve);

        PantryResponse response = mapper.toResponse(pantry);

        ShipmentItemResponse shipmentResponse =
                response.reserves.get(0).shipments.get(0);

        assertNull(shipmentResponse.discardedAtNight);
    }

    @Test
    void whenMappingEmptyPantry_thenResponseHasNoReservesWithStock() {
        Pantry pantry = new Pantry();

        PantryResponse response = mapper.toResponse(pantry);

        assertEquals(0, response.reserves.stream()
                .mapToInt(reserve -> reserve.stockedQuantity)
                .sum());
    }

    private FoodReserve createFoodReserve(
            List<Shipment> shipments,
            int stockedQuantity,
            int totalDiscarded,
            int totalOverflowed
    ) {
        return new FoodReserve(
                A_MAX_CAPACITY,
                shipments,
                stockedQuantity,
                totalDiscarded,
                totalOverflowed,
                A_STOCK_AT_SERVICE_TIME
        );
    }

    private Pantry createPantry(FoodReserve reserve) {
        Kitchen kitchen = new Kitchen(
                A_FOOD_TYPE,
                reserve,
                new FoodReserveShift()
        );

        return new Pantry(
                List.of(),
                List.of(),
                Map.of(A_FOOD_TYPE, kitchen)
        );
    }
}
