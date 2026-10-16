package ca.ulaval.glo4002.inn.interfaces.rest.dto.response;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class LastNightResponse {

    public int night;
    public List<ServingResponse> servings;
    public List<DepartureResponse> departures;

    @JsonCreator
    public LastNightResponse(@JsonProperty(value = "night", required = true) int night,
            @JsonProperty(value = "servings", required = true) List<ServingResponse> servings,
            @JsonProperty(value = "departures", required = true) List<DepartureResponse> departures) {
        this.night = night;
        this.servings = servings;
        this.departures = departures;
    }
}
