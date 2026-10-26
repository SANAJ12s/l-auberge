package ca.ulaval.glo4002.inn.interfaces.rest.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DepartureResponse {

    public String existenceNumber;
    public String cause;

    public DepartureResponse(@JsonProperty(value = "existenceNumber", required = true) String existenceNumber,
            @JsonProperty(value = "cause", required = true) String cause) {
        this.existenceNumber = existenceNumber;
        this.cause = cause;
    }
}
