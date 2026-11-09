package ca.ulaval.glo4002.consulate.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public record FactItemRequest(
        @JsonProperty(value = "type", required = true) String type,
        @JsonProperty(value = "existenceNumber", required = true) String existenceNumber,
        @JsonProperty("dimension") String dimension,
        @JsonProperty("massKg") int massKg,
        @JsonProperty("species") String species
) {
    public FactItemRequest(String type, String existenceNumber) {
        this(type, existenceNumber, null, 0, null);
    }
}