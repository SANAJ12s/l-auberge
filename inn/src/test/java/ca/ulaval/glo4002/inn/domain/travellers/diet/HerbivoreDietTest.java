package ca.ulaval.glo4002.inn.domain.travellers.diet;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Portion;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HerbivoreDietTest {

    private static final int AN_APPETITE = 4;

    @Test
    void whenPortionsFor_thenWholeAppetiteGoesToThePlantReserve() {
        Diet diet = new HerbivoreDiet();

        List<Portion> portions = diet.portionsFor(AN_APPETITE);

        assertEquals(List.of(new Portion(FoodType.PLANT, AN_APPETITE)), portions);
    }
}
