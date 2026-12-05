package ca.ulaval.glo4002.consulate.domain.species;

public class SpeciesFactory {

    public Species createSpecies(String name) {
        SpeciesType type = SpeciesType.fromString(name);
        if (type == null) {
            return null;
        }
        return createSpecies(type);
    }

    public Species createSpecies(SpeciesType type) {
        return switch (type) {
            case QUIDAM -> new Quidam();
            case PYROPHORE -> new Pyrophore();
            case PLANTAGENET -> new Plantagenet();
            case MERFOLK -> new Merfolk();
            case MENHIR -> new Menhir();
        };
    }
}
