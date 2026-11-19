package ca.ulaval.glo4002.inn.domain.travellers.diet;

public class DietFactory {

    private final Servable servable;

    public DietFactory(Servable servable) {
        this.servable = servable;
    }

    public Diet createDiet(DietType dietType) {
        return switch (dietType) {
            case CARNIVORE -> createCarnivoreDiet();
            case HERBIVORE -> createHerbivoreDiet();
            case LITHOVORE -> createLithovoreDiet();
            case OMNIVORE -> createOmnivoreDiet();
        };
    }

    private CarnivoreDiet createCarnivoreDiet() {
        return new CarnivoreDiet(servable);
    }

    private HerbivoreDiet createHerbivoreDiet() {
        return new HerbivoreDiet(servable);
    }

    private LithovoreDiet createLithovoreDiet() {
        return new LithovoreDiet(servable);
    }

    private OmnivoreDiet createOmnivoreDiet() {
        return new OmnivoreDiet(servable);
    }
}
