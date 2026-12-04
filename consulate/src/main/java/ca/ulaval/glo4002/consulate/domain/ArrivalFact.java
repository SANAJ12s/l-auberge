package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.files.PassageFileArchive;
import ca.ulaval.glo4002.consulate.domain.species.Species;

public final class ArrivalFact extends Fact {

    private final HomeDimension homeDimension;
    private final int massKg;
    private final Species species;

    public ArrivalFact(String existenceNumber, HomeDimension homeDimension, int massKg, Species species) {
        super(FactType.TRAVELLER_ADMITTED, existenceNumber);
        this.homeDimension = homeDimension;
        this.massKg = massKg;
        this.species = species;
    }

    @Override
    public void applyTo(PassageFileArchive passageFileArchive, int currentHearing) {
        if (species == null || homeDimension == null) {
            return;
        }
        passageFileArchive.processTravellerArrival(this, currentHearing);
    }

    public HomeDimension getHomeDimension() {
        return homeDimension;
    }

    public Species getSpecies() {
        return species;
    }

    public int getMassKg() {
        return massKg;
    }
}
