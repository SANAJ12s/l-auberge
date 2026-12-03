package ca.ulaval.glo4002.inn.domain.species;

import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;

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
            case METAMORPH -> new Metamorph();
        };
    }

    public StaffSpecies createStaffSpecies(String name) {
        SpeciesType type = SpeciesType.fromString(name);
        return staffSpecies().stream()
                .filter(species -> species.type() == type)
                .findFirst()
                .orElse(null);
    }

    public List<SpeciesType> staffSpeciesSuitedTo(Requirements requirements) {
        return staffSpecies().stream()
                .filter(species -> species.isSuitedTo(requirements))
                .map(StaffSpecies::type)
                .sorted(Comparator.comparing(SpeciesType::name))
                .toList();
    }

    private List<StaffSpecies> staffSpecies() {
        return List.of(new Quidam(), new Pyrophore(), new Plantagenet(), new Merfolk(), new Menhir());
    }
}
