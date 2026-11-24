package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

final class Plantagenet extends Species {

    Plantagenet() {
        super("PLANTAGENET");
    }

    @Override
    public LaneEntryType getLaneEntryType() {
        return LaneEntryType.CURRENT;
    }
}
