package ca.ulaval.glo4002.inn.domain.species;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.Portion;

public interface Species {

    List<Portion> eat(int requiredPortions);

    Species transform();
}
