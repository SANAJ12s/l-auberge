package ca.ulaval.glo4002.inn.interfaces.rest.dto.response;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class HousekeepingResponse {

    public List<String> staffSpeciesRequired;
    public List<Integer> roomNumbers;
    public int occupants;
    public String staffName;

    @JsonCreator
    public HousekeepingResponse(
            @JsonProperty(value = "staffSpeciesRequired", required = true) List<String> staffSpeciesRequired,
            @JsonProperty(value = "roomNumbers", required = true) List<Integer> roomNumbers,
            @JsonProperty(value = "occupants", required = true) int occupants,
            @JsonProperty(value = "staffName") String staffName) {
        this.staffSpeciesRequired = staffSpeciesRequired;
        this.roomNumbers = roomNumbers;
        this.occupants = occupants;
        this.staffName = staffName;
    }
}
