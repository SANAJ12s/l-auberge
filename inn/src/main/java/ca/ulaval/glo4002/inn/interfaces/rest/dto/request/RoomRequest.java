package ca.ulaval.glo4002.inn.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RoomRequest {

    public int roomNumber;
    public String atmosphere;
    public String gravity;
    public String temperature;
    public int capacity;

    public RoomRequest(
            @JsonProperty(value = "roomNumber", required = true) int roomNumber,
            @JsonProperty(value = "atmosphere", required = true) String atmosphere,
            @JsonProperty(value = "gravity", required = true) String gravity,
            @JsonProperty(value = "temperature", required = true) String temperature,
            @JsonProperty(value = "capacity", required = true) int capacity) {
        this.roomNumber = roomNumber;
        this.atmosphere = atmosphere;
        this.gravity = gravity;
        this.temperature = temperature;
        this.capacity = capacity;
    }
}
