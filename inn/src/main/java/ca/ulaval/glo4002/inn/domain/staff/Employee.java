package ca.ulaval.glo4002.inn.domain.staff;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

public class Employee {
    private String staffName;
    private Species species;
    private int consecutiveNights;
    private boolean exhausted;
    private Post currentPost;
    private FoodType currentFoodType;

    public Employee(String name, Species species){
        this.staffName = name;
        this.species = species;
        this.consecutiveNights = 0;
        this.exhausted = false;
        this.currentPost = null;
        this.currentFoodType = null;
    }

    public String getName() { return staffName; }

    public Species getSpecies() {
        return species;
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
}
