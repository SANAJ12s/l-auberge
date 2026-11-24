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

    public Diet createDiet(String diet) {
        return switch (String.valueOf(diet).toUpperCase()) {
            case "PLANT" -> createHerbivoreDiet();
            case "MEAT" -> createCarnivoreDiet();
            case "MINERAL" -> createLithovoreDiet();
            case "OMNIVORE" -> createOmnivoreDiet();
            default -> null;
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
