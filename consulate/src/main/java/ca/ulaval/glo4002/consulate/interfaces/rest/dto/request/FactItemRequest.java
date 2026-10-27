package ca.ulaval.glo4002.consulate.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class FactItemRequest {

    public String type;
    public String existenceNumber;
    public String dimension;
    public int massKg;

    @JsonCreator
    public FactItemRequest(
            @JsonProperty(value = "type", required = true) String type,
            @JsonProperty(value = "existenceNumber", required = true) String existenceNumber,
            @JsonProperty("dimension") String dimension,
            @JsonProperty("massKg") int massKg) {
        this.type = type;
        this.existenceNumber = existenceNumber;
        this.dimension = dimension;
        this.massKg = massKg;
    }

    public FactItemRequest(
            @JsonProperty(value = "type", required = true) String type,
            @JsonProperty(value = "existenceNumber", required = true) String existenceNumber) {
        this.type = type;
        this.existenceNumber = existenceNumber;
    }
}
