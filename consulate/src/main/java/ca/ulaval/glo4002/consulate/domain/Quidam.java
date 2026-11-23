package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

final class Quidam extends Species {

    Quidam() {
        super("QUIDAM");
    }

    @Override
    public LaneEntryType getLaneEntryType() {
        return LaneEntryType.PORTAL;
    }
}
