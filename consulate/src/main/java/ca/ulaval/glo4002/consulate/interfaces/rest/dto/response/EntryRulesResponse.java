package ca.ulaval.glo4002.consulate.interfaces.rest.dto.response;

import java.math.BigDecimal;

import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;

public class EntryRulesResponse {

    private final Dimension dimension;
    private final int entryQuota;
    private final BigDecimal crossingFee;

    public EntryRulesResponse(Dimension dimension, EntryRules rules) {
        this.dimension = dimension;
        this.entryQuota = rules.getEntryQuota();
        this.crossingFee = rules.getCrossingFee();
    }

    public Dimension getDimension() {
        return dimension;
    }

    public int getEntryQuota() {
        return entryQuota;
    }

    public BigDecimal getCrossingFee() {
        return crossingFee;
    }
}
