package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.kitchen.FoodReserve;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.Shipment;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry.PantryItemResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry.PantryResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry.ShipmentItemResponse;

public class PantryMapper {

    public PantryResponse toResponse(Pantry pantry) {
        List<PantryItemResponse> reserves = pantry.getFoodReserves()
                .entrySet()
                .stream()
                .map(entry -> toResponse(entry.getKey(), entry.getValue()))
                .toList();

        return new PantryResponse(reserves);
    }

    private static PantryItemResponse toResponse(FoodType foodType, FoodReserve reserve) {
        List<ShipmentItemResponse> shipments = reserve.getShipments()
                .stream()
                .map(PantryMapper::toResponse)
                .toList();
        return new PantryItemResponse(
                foodType,
                reserve.getMaxFoodCapacity(),
                reserve.getStockedQuantity(),
                shipments,
                reserve.getTotalDiscarded(),
                reserve.getTotalOverflowed());
    }

    private static ShipmentItemResponse toResponse(Shipment shipment) {
        return new ShipmentItemResponse(
                shipment.getQuantity(),
                shipment.getStockedAtNight(),
                shipment.getDiscardedAtNight());
    }
}
