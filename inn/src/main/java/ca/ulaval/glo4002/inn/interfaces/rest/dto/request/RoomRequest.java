package ca.ulaval.glo4002.inn.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RoomRequest(
        @JsonProperty(value = "roomNumber", required = true) int roomNumber,
        @JsonProperty(value = "atmosphere", required = true) String atmosphere,
        @JsonProperty(value = "gravity", required = true) String gravity,
        @JsonProperty(value = "temperature", required = true) String temperature,
        @JsonProperty(value = "capacity", required = true) int capacity) {
}
