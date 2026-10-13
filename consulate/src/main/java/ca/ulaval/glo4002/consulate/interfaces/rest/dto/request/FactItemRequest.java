package ca.ulaval.glo4002.consulate.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public class FactItemRequest {

    public String type;
    public String existenceNumber;
    public String dimension;
    public int massKg;

    public FactItemRequest(
            @JsonProperty(value = "type", required = true) String type,
            @JsonProperty(value = "existenceNumber", required = true) String existenceNumber,
            @JsonProperty(value = "dimension", required = true) String dimension,
            @JsonProperty(value = "massKg", required = true) int massKg
    ) {
        this.type = type;
        this.existenceNumber = existenceNumber;
        this.dimension = dimension;
        this.massKg = massKg;
    }

    public FactItemRequest(
            @JsonProperty(value = "type", required = true) String type,
            @JsonProperty(value = "existenceNumber", required = true) String existenceNumber
    ) {
        this.type = type;
        this.existenceNumber = existenceNumber;
    }
}
