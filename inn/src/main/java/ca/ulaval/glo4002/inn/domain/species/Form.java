package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;

public record Form(Species species, SpeciesType type, ExistenceNumber copiedFrom) {

    static Form natural(Species naturalSpecies) {
        return new Form(naturalSpecies, SpeciesType.METAMORPH, null);
    }

    static Form copyOf(Species model, ExistenceNumber modelExistenceNumber) {
        return new Form(model, model.type(), modelExistenceNumber);
    }

    public boolean isCopy() {
        return copiedFrom != null;
    }
}
