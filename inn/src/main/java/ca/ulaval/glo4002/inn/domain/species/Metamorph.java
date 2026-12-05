package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public class Metamorph extends Species {

    private final Species naturalForm;
    private Species currentForm;
    private SpeciesType currentFormType;
    private ExistenceNumber copiedFrom;

    public Metamorph() {
        this(new Quidam());
    }

    private Metamorph(Species naturalForm) {
        super(naturalForm);
        this.naturalForm = naturalForm;
        revertToNaturalForm();
    }

    @Override
    public SpeciesType type() {
        return SpeciesType.METAMORPH;
    }

    @Override
    public Metamorph copy() {
        Metamorph copy = new Metamorph(naturalForm);
        copy.currentForm = currentForm;
        copy.currentFormType = currentFormType;
        copy.copiedFrom = copiedFrom;
        return copy;
    }

    @Override
    public boolean isSuitedTo(Requirements roomRequirements) {
        return currentForm.isSuitedTo(roomRequirements);
    }

    @Override
    public Meal mealFor(int appetite) {
        return currentForm.mealFor(appetite);
    }

    public void imitate(Species model, ExistenceNumber modelExistenceNumber) {
        currentForm = model;
        currentFormType = model.type();
        copiedFrom = modelExistenceNumber;
    }

    public void revertToNaturalForm() {
        currentForm = naturalForm;
        currentFormType = type();
        copiedFrom = null;
    }

    public Species naturalForm() {
        return naturalForm;
    }

    public SpeciesType currentForm() {
        return currentFormType;
    }

    public ExistenceNumber copiedFrom() {
        return copiedFrom;
    }
}
