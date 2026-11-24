package ca.ulaval.glo4002.inn.domain.travellers.diet;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.Portion;

public interface Diet {

    DietType type();

    List<Portion> portionsFor(int appetite);
}
