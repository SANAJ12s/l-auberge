package ca.ulaval.glo4002.inn.interfaces.rest.dto;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerName;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class OccupantResponse {

    public String existenceNumber;
    public String travellerName;

    @JsonCreator
    public OccupantResponse(
            @JsonProperty(value = "existenceNumber", required = true) String existenceNumber,
            @JsonProperty(value = "travellerName", required = true) String travellerName)
    {
        this.existenceNumber = existenceNumber;
        this.travellerName = travellerName;
    }
}