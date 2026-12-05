package ca.ulaval.glo4002.inn.application;

import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;

public record PresentTravellers(List<Traveller> travellers, Map<Traveller, Metamorph> metamorphs) {
}
