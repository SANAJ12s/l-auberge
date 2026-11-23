package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

final class Pyrophore extends Species {

    Pyrophore() {
        super("PYROPHORE");
    }

    @Override
    public LaneEntryType getLaneEntryType() {
        return LaneEntryType.PORTAL;
    }
}
