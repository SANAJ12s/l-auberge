package ca.ulaval.glo4002.consulate.interfaces.rest.dto.request;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class EntryRulesRequest {

    public List<LaneItemRequest> lanes;

    public EntryRulesRequest(
            @JsonProperty(value = "lanes", required = true) List<LaneItemRequest> lanes) {
        this.lanes = lanes;
    }
}
