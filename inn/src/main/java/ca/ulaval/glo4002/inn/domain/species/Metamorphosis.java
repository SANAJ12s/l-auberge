package ca.ulaval.glo4002.inn.domain.species;

public interface Metamorphosis {

    boolean isPossible();

    Form nextForm(Form currentForm, Form copiedForm);

    SpeciesType visibleType(Form currentForm);
}
