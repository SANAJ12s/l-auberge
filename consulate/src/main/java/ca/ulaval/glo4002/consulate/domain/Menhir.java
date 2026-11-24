package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

final class Menhir extends Species {

    Menhir() {
        super("MENHIR");
    }

    @Override
    public LaneEntryType getLaneEntryType() {
        return LaneEntryType.CONVOY;
    }
}
