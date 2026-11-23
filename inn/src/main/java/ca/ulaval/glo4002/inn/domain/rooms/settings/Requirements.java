package ca.ulaval.glo4002.inn.domain.rooms.settings;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.travellers.Species;

public record Requirements(Atmosphere atmosphere, Gravity gravity, Temperature temperature) {

    public List<Species> suitedSpecies() {
        return Arrays.stream(Species.values())
                .filter(species -> species.getSuitableAmbiance().equals(this))
                .sorted(Comparator.comparing(Species::name))
                .toList();
    }
}
