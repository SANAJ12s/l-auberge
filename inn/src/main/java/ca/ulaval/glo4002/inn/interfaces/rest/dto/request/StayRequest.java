package ca.ulaval.glo4002.inn.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public class StayRequest {

    public String existenceNumber;
    public String travellerName;
    public String species;
    public int massKg;
    public String homeDimension;
    public String roomPackage;
    public int nights;

    public StayRequest(
            @JsonProperty(value = "existenceNumber", required = true) String existenceNumber,
            @JsonProperty(value = "travellerName", required = true) String travellerName,
            @JsonProperty(value = "species", required = true) String species,
            @JsonProperty(value = "massKg", required = true) int massKg,
            @JsonProperty(value = "homeDimension", required = true) String homeDimension,
            @JsonProperty(value = "package", required = true) String roomPackage,
            @JsonProperty(value = "nights", required = true) int nights) {
        this.existenceNumber = existenceNumber;
        this.travellerName = travellerName;
        this.species = species;
        this.massKg = massKg;
        this.homeDimension = homeDimension;
        this.roomPackage = roomPackage;
        this.nights = nights;
    }
}
