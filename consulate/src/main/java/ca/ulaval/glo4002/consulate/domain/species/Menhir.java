package ca.ulaval.glo4002.consulate.domain.species;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public final class Menhir extends Species {

    public Menhir() {
        super(LaneEntryType.CONVOY);
    }

    @Override
    public SpeciesType type() {
        return SpeciesType.MENHIR;
    }
}
