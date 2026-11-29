package ca.ulaval.glo4002.inn.domain.species;

public class Shapeshifting implements Metamorphosis {

    @Override
    public boolean isPossible() {
        return true;
    }

    @Override
    public Form nextForm(Form currentForm, Form copiedForm) {
        return copiedForm;
    }

    @Override
    public SpeciesType visibleType(Form currentForm) {
        return currentForm.type();
    }
}
