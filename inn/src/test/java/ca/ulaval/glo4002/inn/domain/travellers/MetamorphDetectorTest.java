package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.species.Menhir;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.Quidam;
import ca.ulaval.glo4002.inn.domain.species.Species;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class MetamorphDetectorTest {

    private static final int MASS_KG = 80;

    private final MetamorphFinder metamorphDetector = new MetamorphFinder();

    private final Metamorph metamorph = new Metamorph();
    private final Traveller metamorphTraveller = traveller("EX-1", "Mo", metamorph);
    private final Traveller quidam = traveller("EX-2", "Ari", new Quidam());
    private final Traveller menhir = traveller("EX-3", "Zia", new Menhir());

    @Test
    void givenMixedTravellers_whenDetectMetamorphs_thenOnlyMetamorphsAreKept() {
        List<Traveller> detected = List.copyOf(
                metamorphDetector.findMetamorphs(List.of(quidam, metamorphTraveller, menhir)).keySet());

        assertEquals(List.of(metamorphTraveller), detected);
    }

    @Test
    void givenAMetamorphTraveller_whenDetectMetamorphs_thenItsMetamorphIsProvided() {
        Metamorph detected = metamorphDetector.findMetamorphs(List.of(metamorphTraveller)).get(metamorphTraveller);

        assertSame(metamorph, detected);
    }

    @Test
    void givenSeveralMetamorphs_whenDetectMetamorphs_thenTheirOrderIsPreserved() {
        Traveller otherMetamorph = traveller("EX-4", "Bo", new Metamorph());

        List<Traveller> detected = List.copyOf(
                metamorphDetector.findMetamorphs(List.of(otherMetamorph, metamorphTraveller)).keySet());

        assertEquals(List.of(otherMetamorph, metamorphTraveller), detected);
    }

    @Test
    void givenMixedTravellers_whenExcludeMetamorphs_thenOnlyOtherTravellersRemain() {
        List<Traveller> remaining = metamorphDetector.excludeMetamorphs(List.of(quidam, metamorphTraveller, menhir));

        assertEquals(List.of(quidam, menhir), remaining);
    }

    private Traveller traveller(String existenceNumber, String name, Species species) {
        return new Traveller(new ExistenceNumber(existenceNumber), name, species, MASS_KG, HomeDimension.SALARIA);
    }
}
