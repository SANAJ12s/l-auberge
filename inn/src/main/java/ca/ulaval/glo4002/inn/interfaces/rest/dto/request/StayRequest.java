package ca.ulaval.glo4002.inn.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StayRequest(
        @JsonProperty(value = "existenceNumber", required = true) String existenceNumber,
        @JsonProperty(value = "travellerName", required = true) String travellerName,
        @JsonProperty(value = "species", required = true) String species,
        @JsonProperty(value = "massKg", required = true) int massKg,
        @JsonProperty(value = "homeDimension", required = true) String homeDimension,
        @JsonProperty(value = "package", required = true) String roomPackage,
        @JsonProperty(value = "nights", required = true) int nights,
        @JsonProperty("privateRoom") boolean privateRoom) {
}
