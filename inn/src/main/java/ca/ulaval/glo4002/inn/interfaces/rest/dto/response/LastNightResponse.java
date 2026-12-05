package ca.ulaval.glo4002.inn.interfaces.rest.dto.response;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class LastNightResponse {

    public int night;
    public List<ServingResponse> servings;
    public List<DepartureResponse> departures;
    public ShiftResponse shift;
    public List<TransformationResponse> transformations;

    @JsonCreator
    public LastNightResponse(@JsonProperty(value = "night", required = true) int night,
            @JsonProperty(value = "servings", required = true) List<ServingResponse> servings,
            @JsonProperty(value = "departures", required = true) List<DepartureResponse> departures,
            @JsonProperty(value = "shift", required = true) ShiftResponse shift,
            @JsonProperty(value = "transformations", required = true) List<TransformationResponse> transformations) {
        this.night = night;
        this.servings = servings;
        this.departures = departures;
        this.shift = shift;
        this.transformations = transformations;
    }
}
