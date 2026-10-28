package ca.ulaval.glo4002.inn.interfaces.rest.dto.response;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ShiftResponse {

    public String staffingPolicy;
    public String freshnessPolicy;
    public List<HousekeepingResponse> housekeeping;
    public List<ReserveResponse> reserves;
    public List<String> resting;
    public List<String> exhausted;

    @JsonCreator
    public ShiftResponse(@JsonProperty(value = "staffingPolicy") String staffingPolicy,
            @JsonProperty(value = "freshnessPolicy") String freshnessPolicy,
            @JsonProperty(value = "housekeeping", required = true) List<HousekeepingResponse> housekeeping,
            @JsonProperty(value = "reserves", required = true) List<ReserveResponse> reserves,
            @JsonProperty(value = "resting", required = true) List<String> resting,
            @JsonProperty(value = "exhausted", required = true) List<String> exhausted) {
        this.staffingPolicy = staffingPolicy;
        this.freshnessPolicy = freshnessPolicy;
        this.housekeeping = housekeeping;
        this.reserves = reserves;
        this.resting = resting;
        this.exhausted = exhausted;
    }
}
