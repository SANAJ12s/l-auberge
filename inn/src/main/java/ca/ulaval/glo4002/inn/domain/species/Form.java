package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public record Form(SpeciesType type, Requirements requirements, Diet diet, ExistenceNumber copiedFrom) {

    public Form(SpeciesType type, Requirements requirements, Diet diet) {
        this(type, requirements, diet, null);
    }

    public Form withCopiedFrom(ExistenceNumber modelExistenceNumber) {
        return new Form(type, requirements, diet, modelExistenceNumber);
    }

    public boolean isSuitedTo(Requirements roomRequirements) {
        return requirements.equals(roomRequirements);
    }

    public Meal mealFor(int appetite) {
        return new Meal(appetite, diet);
    }
}
