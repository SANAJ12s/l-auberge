package ca.ulaval.glo4002.inn.domain.travellers.diet;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Portion;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LithovoreDietTest {

    private static final int AN_APPETITE = 4;

    @Test
    void whenPortionsFor_thenWholeAppetiteGoesToTheMineralReserve() {
        Diet diet = new LithovoreDiet();

        List<Portion> portions = diet.portionsFor(AN_APPETITE);

        assertEquals(List.of(new Portion(FoodType.MINERAL, AN_APPETITE)), portions);
    }
}
