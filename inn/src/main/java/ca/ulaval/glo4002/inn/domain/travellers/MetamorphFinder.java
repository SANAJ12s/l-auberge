package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.species.Metamorph;

public class MetamorphFinder {

    public Map<Traveller, Metamorph> findMetamorphs(List<Traveller> travellers) {
        Map<Traveller, Metamorph> metamorphs = new LinkedHashMap<>();
        for (Traveller traveller : travellers) {
            if (traveller.getSpecies() instanceof Metamorph metamorph) { // 😭😭😭😭😭😭😭😭😭😭😭
                metamorphs.put(traveller, metamorph);
            }
        }
        return metamorphs;
    }

    public List<Traveller> excludeMetamorphs(List<Traveller> travellers) {
        Map<Traveller, Metamorph> metamorphs = findMetamorphs(travellers);
        return travellers.stream()
                .filter(traveller -> !metamorphs.containsKey(traveller))
                .toList();
    }
}
