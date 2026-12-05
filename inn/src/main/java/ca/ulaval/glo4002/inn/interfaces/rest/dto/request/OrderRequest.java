package ca.ulaval.glo4002.inn.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OrderRequest(
        @JsonProperty(value = "foodType", required = true) String foodType,
        @JsonProperty(value = "quantity", required = true) int quantity,
        @JsonProperty(value = "deliveryDelay", required = true) int deliveryDelay) {
}
