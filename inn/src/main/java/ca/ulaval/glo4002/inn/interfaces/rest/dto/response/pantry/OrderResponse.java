package ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

public class OrderResponse {

    public FoodType foodType;
    public int quantity;
    public int orderedAtNight;
    public int deliveryNight;

    @JsonCreator
    public OrderResponse(
            @JsonProperty(value = "foodType", required = true) FoodType foodType,
            @JsonProperty(value = "quantity", required = true) int quantity,
            @JsonProperty(value = "orderedAtNight", required = true) int orderedAtNight,
            @JsonProperty(value = "deliveryNight", required = true) int deliveryNight) {
        this.foodType = foodType;
        this.quantity = quantity;
        this.orderedAtNight = orderedAtNight;
        this.deliveryNight = deliveryNight;
    }
}
