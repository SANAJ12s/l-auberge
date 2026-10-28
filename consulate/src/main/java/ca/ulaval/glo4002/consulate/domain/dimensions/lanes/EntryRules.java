package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;
import java.util.Objects;

public class EntryRules {

    private Integer entryQuota;
    private BigDecimal crossingFee;

    public EntryRules(Integer entryQuota, BigDecimal crossingFee) {
        this.entryQuota = entryQuota;
        this.crossingFee = Objects.requireNonNull(crossingFee);
    }

    private EntryRules() {
    }

    /**
     * Rebuilds stored rules as they were, including the null quota and fee of a
     * closed lane.
     */
    public static EntryRules restore(Integer entryQuota, BigDecimal crossingFee) {
        EntryRules entryRules = new EntryRules();
        entryRules.entryQuota = entryQuota;
        entryRules.crossingFee = crossingFee;
        return entryRules;
    }

    public EntryRules copy() {
        return restore(entryQuota, crossingFee);
    }

    public Integer getEntryQuota() {
        return entryQuota;
    }

    public BigDecimal getCrossingFee() {
        return crossingFee;
    }

    public void setEntryQuota(Integer entryQuota) {
        this.entryQuota = entryQuota;
    }

    public void setCrossingFee(BigDecimal crossingFee) {
        this.crossingFee = crossingFee;
    }

    public Integer calculateThreshold() {
        int halfQuota = entryQuota / 2;
        if (entryQuota % 2 != 0) {
            halfQuota++;
        }

        return halfQuota;
    }
}
