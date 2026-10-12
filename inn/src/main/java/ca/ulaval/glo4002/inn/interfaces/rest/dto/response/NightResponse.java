package ca.ulaval.glo4002.inn.interfaces.rest.dto.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class NightResponse {

    public int number;

    @JsonCreator
    public NightResponse(@JsonProperty(value = "number", required = true) int number) {
        this.number = number;
    }
}
