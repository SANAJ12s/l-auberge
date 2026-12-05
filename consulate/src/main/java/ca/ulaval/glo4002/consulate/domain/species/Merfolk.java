package ca.ulaval.glo4002.consulate.domain.species;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public final class Merfolk extends Species {

    public Merfolk() {
        super(LaneEntryType.CURRENT);
    }

    @Override
    public SpeciesType type() {
        return SpeciesType.MERFOLK;
    }
}
