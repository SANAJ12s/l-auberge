package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public class Species {

    private final Form naturalForm;
    private final Metamorphosis metamorphosis;
    private Form currentForm;

    public Species(Form naturalForm, Metamorphosis metamorphosis) {
        this.naturalForm = naturalForm;
        this.metamorphosis = metamorphosis;
        this.currentForm = naturalForm;
    }

    public SpeciesType type() {
        return naturalForm.type();
    }

    public boolean isSuitedTo(Requirements roomRequirements) {
        return currentForm.isSuitedTo(roomRequirements);
    }

    public Meal mealFor(int appetite) {
        return currentForm.mealFor(appetite);
    }

    public boolean canMetamorph() {
        return metamorphosis.isPossible();
    }

    public Form formToCopy(ExistenceNumber ownerExistenceNumber) {
        return currentForm.withCopiedFrom(ownerExistenceNumber);
    }

    public void metamorphInto(Form copiedForm) {
        currentForm = metamorphosis.nextForm(currentForm, copiedForm);
    }

    public void revertToNaturalForm() {
        currentForm = naturalForm;
    }

    public SpeciesType currentForm() {
        return metamorphosis.visibleType(currentForm);
    }

    public ExistenceNumber copiedFrom() {
        return currentForm.copiedFrom();
    }
}
