package ca.ulaval.glo4002.inn.interfaces.rest.dto.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class InnStateResponse {

    public final int currentNight;

    @JsonCreator
    public InnStateResponse(@JsonProperty(value = "currentNight", required = true) int currentNight) {
        this.currentNight = currentNight;
    }
}
