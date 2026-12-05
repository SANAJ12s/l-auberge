package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public class Metamorph extends Species {

    private final Species naturalForm;
    private Form form;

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
    public boolean isSuitedTo(Requirements roomRequirements) {
        return form.species().isSuitedTo(roomRequirements);
    }

    @Override
    public Meal mealFor(int appetite) {
        return form.species().mealFor(appetite);
    }

    public void imitate(Species model, ExistenceNumber modelExistenceNumber) {
        form = Form.copyOf(model, modelExistenceNumber);
    }

    public void revertToNaturalForm() {
        form = Form.natural(naturalForm);
    }

    public boolean isImitating() {
        return form.isCopy();
    }

    public Species naturalForm() {
        return naturalForm;
    }

    public SpeciesType currentForm() {
        return form.type();
    }

    public ExistenceNumber copiedFrom() {
        return form.copiedFrom();
    }
}
