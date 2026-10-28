package ca.ulaval.glo4002.inn.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public class StaffingPolicyRequest {

    public String staffingPolicy;

    public StaffingPolicyRequest(
            @JsonProperty(value = "staffingPolicy", required = true) String staffingPolicy) {
        this.staffingPolicy = staffingPolicy;
    }
}
