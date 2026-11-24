package ca.ulaval.glo4002.inn.domain.travellers.diet;

public class DietFactory {

    public Diet createDiet(DietType dietType) {
        return switch (dietType) {
            case CARNIVORE -> createCarnivoreDiet();
            case HERBIVORE -> createHerbivoreDiet();
            case LITHOVORE -> createLithovoreDiet();
            case OMNIVORE -> createOmnivoreDiet();
        };
    }

    private CarnivoreDiet createCarnivoreDiet() {
        return new CarnivoreDiet();
    }

    private HerbivoreDiet createHerbivoreDiet() {
        return new HerbivoreDiet();
    }

    private LithovoreDiet createLithovoreDiet() {
        return new LithovoreDiet();
    }

    private OmnivoreDiet createOmnivoreDiet() {
        return new OmnivoreDiet();
    }
}
