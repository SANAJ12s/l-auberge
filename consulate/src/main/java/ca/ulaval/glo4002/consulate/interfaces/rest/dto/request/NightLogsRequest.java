package ca.ulaval.glo4002.consulate.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class NightLogsRequest {

    public int night;
    public List<FactItemRequest> facts;

    public NightLogsRequest(
            @JsonProperty(value = "night", required = true) int night,
            @JsonProperty(value = "facts", required = true) List<FactItemRequest> facts) {
        this.night = night;
        this.facts = facts;
    }
}
