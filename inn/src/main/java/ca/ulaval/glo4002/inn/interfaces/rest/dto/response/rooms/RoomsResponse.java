package ca.ulaval.glo4002.inn.interfaces.rest.dto.response.rooms;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.OccupantResponse;

public class RoomsResponse {

    public int roomNumber;
    public Boolean cleanedLastNight;
    public String atmosphere;
    public String gravity;
    public String temperature;
    public int capacity;
    public int freePlaces;
    public List<OccupantResponse> occupants;

    @JsonCreator
    public RoomsResponse(
            @JsonProperty(value = "roomNumber", required = true) int roomNumber,
            @JsonProperty(value = "cleanedLastNight") Boolean cleanedLastNight,
            @JsonProperty(value = "atmosphere", required = true) String atmosphere,
            @JsonProperty(value = "gravity", required = true) String gravity,
            @JsonProperty(value = "temperature", required = true) String temperature,
            @JsonProperty(value = "capacity", required = true) int capacity,
            @JsonProperty(value = "freePlaces", required = true) int freePlaces,
            @JsonProperty(value = "occupants", required = true) List<OccupantResponse> occupants) {
        this.roomNumber = roomNumber;
        this.cleanedLastNight = cleanedLastNight;
        this.atmosphere = atmosphere;
        this.gravity = gravity;
        this.temperature = temperature;
        this.capacity = capacity;
        this.freePlaces = freePlaces;
        this.occupants = occupants;
    }
}
