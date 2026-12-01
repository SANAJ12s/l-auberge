package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public class Metamorph extends Species {

    private final Species naturalForm;
    private Species currentForm;
    private ExistenceNumber copiedFrom;

    public Metamorph() {
        this(new Quidam());
    }

    private Metamorph(Species naturalForm) {
        super(naturalForm);
        this.naturalForm = naturalForm;
        this.currentForm = naturalForm;
    }

    @Override
    public SpeciesType type() {
        return SpeciesType.METAMORPH;
    }

    @Override
    public boolean isSuitedTo(Requirements roomRequirements) {
        return currentForm.isSuitedTo(roomRequirements);
    }

    @Override
    public Meal mealFor(int appetite) {
        return currentForm.mealFor(appetite);
    }

    public void imitate(Species form, ExistenceNumber copiedFrom) {
        this.currentForm = form;
        this.copiedFrom = copiedFrom;
    }

    public void returnToNaturalForm() {
        this.currentForm = naturalForm;
        this.copiedFrom = null;
    }

    public ExistenceNumber copiedFrom() {
        return copiedFrom;
    }
}
