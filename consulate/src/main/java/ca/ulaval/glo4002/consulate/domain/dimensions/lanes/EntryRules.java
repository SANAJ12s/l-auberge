package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;
import java.util.Objects;

public final class EntryRules {

    private final int entryQuota;
    private final BigDecimal crossingFee;

    public EntryRules(int entryQuota, BigDecimal crossingFee) {
        this.entryQuota = entryQuota;
        this.crossingFee = Objects.requireNonNull(crossingFee);
    }

    public int getEntryQuota() {
        return entryQuota;
    }

    public BigDecimal getCrossingFee() {
        return crossingFee;
    }
}
