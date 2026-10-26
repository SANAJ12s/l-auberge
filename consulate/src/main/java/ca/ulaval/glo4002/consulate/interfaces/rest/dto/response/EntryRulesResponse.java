package ca.ulaval.glo4002.consulate.interfaces.rest.dto.response;

import java.math.BigDecimal;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;

public class EntryRulesResponse {

    private final HomeDimension dimension;
    private final int entryQuota;
    private final BigDecimal crossingFee;

    public EntryRulesResponse(HomeDimension dimension, EntryRules rules) {
        this.dimension = dimension;
        this.entryQuota = rules.getEntryQuota();
        this.crossingFee = rules.getCrossingFee();
    }

    public HomeDimension getDimension() {
        return dimension;
    }

    public int getEntryQuota() {
        return entryQuota;
    }

    public BigDecimal getCrossingFee() {
        return crossingFee;
    }
}
