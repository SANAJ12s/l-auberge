package ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ShipmentItemResponse {

    public int quantity;
    public int stockedAtNight;
    public Integer discardedAtNight;

    @JsonCreator
    public ShipmentItemResponse(
            @JsonProperty(value = "quantity", required = true) int quantity,
            @JsonProperty(value = "stockedAtNight", required = true) int stockedAtNight,
            @JsonProperty(value = "discardedAtNight", required = true) Integer discardedAtNight) {
        this.quantity = quantity;
        this.stockedAtNight = stockedAtNight;
        this.discardedAtNight = discardedAtNight;
    }
}
