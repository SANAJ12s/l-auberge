package ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

public class PantryItemResponse {

    public FoodType foodType;
    public int maxCapacity;
    public int stockedQuantity;
    public List<ShipmentItemResponse> shipments;
    public int totalDiscarded;
    public int totalOverflowed;

    @JsonCreator
    public PantryItemResponse(
            @JsonProperty(value = "foodType", required = true) FoodType foodType,
            @JsonProperty(value = "maxCapacity", required = true) int maxCapacity,
            @JsonProperty(value = "stockedQuantity", required = true) int stockedQuantity,
            @JsonProperty(value = "shipments", required = true) List<ShipmentItemResponse> shipments,
            @JsonProperty(value = "totalDiscarded", required = true) int totalDiscarded,
            @JsonProperty(value = "totalOverflowed", required = true) int totalOverflowed) {
        this.foodType = foodType;
        this.maxCapacity = maxCapacity;
        this.stockedQuantity = stockedQuantity;
        this.shipments = shipments;
        this.totalDiscarded = totalDiscarded;
        this.totalOverflowed = totalOverflowed;
    }
}
