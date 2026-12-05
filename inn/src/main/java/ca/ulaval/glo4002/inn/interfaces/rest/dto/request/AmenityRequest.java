package ca.ulaval.glo4002.inn.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AmenityRequest(
        @JsonProperty(value = "amenity", required = true) String amenity,
        @JsonProperty("diet") String diet) {
}
