package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import ca.ulaval.glo4002.consulate.domain.Piece;

public record EntryRules(Integer entryQuota, Piece crossingFee) {

    public static EntryRules closed() {
        return new EntryRules(null, null);

    }

}
