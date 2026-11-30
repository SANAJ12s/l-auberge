package ca.ulaval.glo4002.inn.domain.species;

public class NoMetamorphosis implements Metamorphosis {

    @Override
    public boolean isPossible() {
        return false;
    }

    @Override
    public Form nextForm(Form currentForm, Form copiedForm) {
        return currentForm;
    }

    @Override
    public SpeciesType visibleType(Form currentForm) {
        return null;
    }
}
