package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

final class Merfolk extends Species {

    Merfolk() {
        super("MERFOLK");
    }

    @Override
    public LaneEntryType getLaneEntryType() {
        return LaneEntryType.CURRENT;
    }
}
