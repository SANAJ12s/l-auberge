package ca.ulaval.glo4002.inn.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RoomReconfigurationRequest {

    public String atmosphere;
    public String gravity;
    public String temperature;
    public int capacity;

    public RoomReconfigurationRequest(
            @JsonProperty(value = "atmosphere", required = true) String atmosphere,
            @JsonProperty(value = "gravity", required = true) String gravity,
            @JsonProperty(value = "temperature", required = true) String temperature,
            @JsonProperty(value = "capacity", required = true) int capacity) {
        this.atmosphere = atmosphere;
        this.gravity = gravity;
        this.temperature = temperature;
        this.capacity = capacity;
    }
}
