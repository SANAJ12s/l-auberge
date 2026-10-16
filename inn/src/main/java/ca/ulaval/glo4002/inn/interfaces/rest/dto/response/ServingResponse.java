package ca.ulaval.glo4002.inn.interfaces.rest.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ServingResponse {

    public String existenceNumber;
    public String foodType;
    public int required;
    public int received;

    public ServingResponse(@JsonProperty(value = "existenceNumber", required = true) String existenceNumber,
            @JsonProperty(value = "foodType", required = true) String foodType,
            @JsonProperty(value = "required", required = true) int required,
            @JsonProperty(value = "received", required = true) int received) {
        this.existenceNumber = existenceNumber;
        this.foodType = foodType;
        this.required = required;
        this.received = received;
    }
}
