package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.util.Objects;

import ca.ulaval.glo4002.consulate.domain.Piece;

public class EntryRules {

    private Integer entryQuota;
    private Piece crossingFee;

    public EntryRules(Integer entryQuota, Piece crossingFee) {
        this.entryQuota = entryQuota;
        this.crossingFee = Objects.requireNonNull(crossingFee);
    }

    private EntryRules() {
    }

    public static EntryRules restore(Integer entryQuota, Piece crossingFee) {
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

    public Piece getCrossingFee() {
        return crossingFee;
    }

    public void setEntryQuota(Integer entryQuota) {
        this.entryQuota = entryQuota;
    }

    public void setCrossingFee(Piece crossingFee) {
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
