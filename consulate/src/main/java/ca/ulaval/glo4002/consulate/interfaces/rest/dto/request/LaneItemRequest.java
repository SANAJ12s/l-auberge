package ca.ulaval.glo4002.consulate.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LaneItemRequest {
    public String lane;
    public int entryQuota;
    public float crossingFee;

    public LaneItemRequest(
            @JsonProperty(value = "lane", required = true) String lane,
            @JsonProperty(value = "entryQuota", required = true) int entryQuota,
            @JsonProperty(value = "crossingFee", required = true) float crossingFee
    ) {
        this.lane = lane;
        this.entryQuota = entryQuota;
        this.crossingFee = crossingFee;
    }
}
