package ca.ulaval.glo4002.inn.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SubscriptionRequest(
        @JsonProperty(value = "subscriptionName", required = true) String subscriptionName,
        @JsonProperty(value = "foodType", required = true) String foodType,
        @JsonProperty(value = "quantity", required = true) int quantity,
        @JsonProperty(value = "period", required = true) int period) {
}
