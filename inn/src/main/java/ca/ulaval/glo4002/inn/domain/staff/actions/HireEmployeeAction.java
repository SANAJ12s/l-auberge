package ca.ulaval.glo4002.inn.domain.staff.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;

public record HireEmployeeAction(String staffName, NonMetamorphableSpecies species) implements Action {

    @Override
    public void execute(Inn inn) {
        inn.hireEmployee(staffName, species);
    }
}
