package ca.ulaval.glo4002.inn.domain.species;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.travellers.diet.PortionWidthdrawal;

public interface Species {

    List<PortionWidthdrawal> eat(int requiredPortions);

    Species transform();
}
