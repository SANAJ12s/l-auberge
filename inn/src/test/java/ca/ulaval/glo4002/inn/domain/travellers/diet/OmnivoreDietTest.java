package ca.ulaval.glo4002.inn.domain.travellers.diet;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Portion;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OmnivoreDietTest {

    private static final int AN_EVEN_APPETITE = 4;
    private static final int HALF_OF_THE_EVEN_APPETITE = 2;
    private static final int AN_ODD_APPETITE = 3;
    private static final int ROUNDED_UP_HALF_OF_THE_ODD_APPETITE = 2;

    private final Diet diet = new OmnivoreDiet();

    @Test
    void givenEvenAppetite_whenPortionsFor_thenEachOfPlantAndMeatGetsHalf() {
        List<Portion> portions = diet.portionsFor(AN_EVEN_APPETITE);

        assertEquals(List.of(new Portion(FoodType.PLANT, HALF_OF_THE_EVEN_APPETITE),
                new Portion(FoodType.MEAT, HALF_OF_THE_EVEN_APPETITE)), portions);
    }

    @Test
    void givenOddAppetite_whenPortionsFor_thenEachOfPlantAndMeatGetsTheRoundedUpHalf() {
        List<Portion> portions = diet.portionsFor(AN_ODD_APPETITE);

        assertEquals(List.of(new Portion(FoodType.PLANT, ROUNDED_UP_HALF_OF_THE_ODD_APPETITE),
                new Portion(FoodType.MEAT, ROUNDED_UP_HALF_OF_THE_ODD_APPETITE)), portions);
    }
}
