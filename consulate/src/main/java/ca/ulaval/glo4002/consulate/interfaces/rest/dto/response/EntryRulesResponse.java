
package ca.ulaval.glo4002.consulate.interfaces.rest.dto.response;

import java.math.BigDecimal;

import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.EntryRules;
import com.fasterxml.jackson.annotation.JsonCreator;

import com.fasterxml.jackson.annotation.JsonProperty;

public class EntryRulesResponse {

    public String dimension;
    public int entryQuota;
    public float crossingFee;

    @JsonCreator
    public EntryRulesResponse(
            @JsonProperty(value = "dimension", required = true) String dimension,
            @JsonProperty(value = "entryQuota", required = true) int entryQuota,
            @JsonProperty(value = "crossingFee", required = true) float crossingFee) {
        this.dimension = dimension;
        this.entryQuota = entryQuota;
        this.crossingFee = crossingFee;
    }
}