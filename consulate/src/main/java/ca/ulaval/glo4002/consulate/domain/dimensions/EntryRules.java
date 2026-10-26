package ca.ulaval.glo4002.consulate.domain.dimensions;

import ca.ulaval.glo4002.consulate.domain.Piece;
import java.util.Objects;

public final class EntryRules {

    private final int entryQuota;
    private final Piece crossingFee;

    public EntryRules(int entryQuota, Piece crossingFee) {
        this.entryQuota = entryQuota;
        this.crossingFee = Objects.requireNonNull(crossingFee);
    }

    public int getEntryQuota() {
        return entryQuota;
    }

    public Piece getCrossingFee() {
        return crossingFee;
    }
}
