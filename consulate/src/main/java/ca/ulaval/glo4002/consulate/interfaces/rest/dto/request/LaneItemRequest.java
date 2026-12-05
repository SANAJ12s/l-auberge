package ca.ulaval.glo4002.consulate.interfaces.rest.dto.request;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LaneItemRequest(
        @JsonProperty(value = "lane", required = true) String lane,
        @JsonProperty(value = "entryQuota", required = true) int entryQuota,
        @JsonProperty(value = "crossingFee", required = true) BigDecimal crossingFee) {
}
