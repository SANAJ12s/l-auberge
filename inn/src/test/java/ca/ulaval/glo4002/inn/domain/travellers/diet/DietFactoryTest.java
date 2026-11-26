package ca.ulaval.glo4002.inn.domain.travellers.diet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DietFactoryTest {

    private DietFactory dietFactory;

    @BeforeEach
    void setUp() {
        dietFactory = new DietFactory();
    }

    @Test
    void givenPlant_whenCreateDiet_thenHerbivoreDiet() {
        Diet diet = dietFactory.createDiet("PLANT");

        assertEquals(new HerbivoreDiet(), diet);
    }

    @Test
    void givenMeat_whenCreateDiet_thenCarnivoreDiet() {
        Diet diet = dietFactory.createDiet("MEAT");

        assertEquals(new CarnivoreDiet(), diet);
    }

    @Test
    void givenMineral_whenCreateDiet_thenLithovoreDiet() {
        Diet diet = dietFactory.createDiet("MINERAL");

        assertEquals(new LithovoreDiet(), diet);
    }

    @Test
    void givenOmnivore_whenCreateDiet_thenOmnivoreDiet() {
        Diet diet = dietFactory.createDiet("OMNIVORE");

        assertEquals(new OmnivoreDiet(), diet);
    }

    @Test
    void givenUnknownDiet_whenCreateDiet_thenNoDiet() {
        Diet diet = dietFactory.createDiet("FISH");

        assertNull(diet);
    }
}
