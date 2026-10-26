package ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TravellerResponse {

    public String existenceNumber;
    public String travellerName;
    public String species;
    public int massKg;
    public String homeDimension;
    public List<StayResponse> stays;

    @JsonCreator
    public TravellerResponse(
            @JsonProperty(value = "existenceNumber", required = true) String existenceNumber,
            @JsonProperty(value = "travellerName", required = true) String travellerName,
            @JsonProperty(value = "species", required = true) String species,
            @JsonProperty(value = "massKg", required = true) int massKg,
            @JsonProperty(value = "homeDimension", required = true) String homeDimension,
            @JsonProperty(value = "stays", required = true) List<StayResponse> stays) {
        this.existenceNumber = existenceNumber;
        this.travellerName = travellerName;
        this.species = species;
        this.massKg = massKg;
        this.homeDimension = homeDimension;
        this.stays = stays;
    }
}
