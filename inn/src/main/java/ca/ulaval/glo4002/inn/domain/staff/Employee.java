package ca.ulaval.glo4002.inn.domain.staff;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.species.StaffSpecies;

public class Employee {

    private String staffName;
    private StaffSpecies species;
    private int consecutiveNights;
    private boolean exhausted;
    private Post currentPost;
    private FoodType currentFoodType;

    public Employee(String name, StaffSpecies species) {
        this.staffName = name;
        this.species = species;
        this.consecutiveNights = 0;
        this.exhausted = false;
        this.currentPost = null;
        this.currentFoodType = null;
    }

    public Employee(String name, StaffSpecies species, int consecutiveNights, boolean exhausted,
            Post currentPost, FoodType currentFoodType) {
        this.staffName = name;
        this.species = species;
        this.consecutiveNights = consecutiveNights;
        this.exhausted = exhausted;
        this.currentPost = currentPost;
        this.currentFoodType = currentFoodType;
    }

    public Employee copy() {
        return new Employee(staffName, species, consecutiveNights, exhausted, currentPost, currentFoodType);
    }

    public String getName() {
        return staffName;
    }

    public SpeciesType getSpeciesType() {
        return species.type();
    }

    public int getConsecutiveNights() {
        return consecutiveNights;
    }

    public boolean isExhausted() {
        return exhausted;
    }

    public Post getCurrentPost() {
        return currentPost;
    }

    public FoodType getCurrentFoodType() {
        return currentFoodType;
    }

    public void assignPost(Post post, FoodType foodType) {
        this.currentPost = post;
        this.currentFoodType = foodType;
    }

    public void endNight() {
        consecutiveNights++;
        if (currentPost == null) {
            consecutiveNights = 0;
            exhausted = false;
        }
        if (consecutiveNights >= 3) {
            exhausted = true;
        }
    }

    public void startNight() {
        currentPost = null;
        currentFoodType = null;
    }

    public boolean isSuitableAmbiance(Requirements requirements) {
        return species.isSuitedTo(requirements);
    }

    public boolean produces(FoodType foodType) {
        return species.produces(foodType);
    }

    public int cookingYield(FoodType foodType) {
        return species.cookingYield(foodType);
    }
}
