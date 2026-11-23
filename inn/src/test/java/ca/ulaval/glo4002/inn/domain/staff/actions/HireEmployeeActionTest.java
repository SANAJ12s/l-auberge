package ca.ulaval.glo4002.inn.domain.staff.actions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class HireEmployeeActionTest {

    private static final String A_STAFF_NAME = "Ortie";

    @Mock
    private NonMetamorphableSpecies species;
    @Mock
    private Inn inn;

    @Test
    void whenExecute_thenInnHiresTheEmployee() {
        HireEmployeeAction action = new HireEmployeeAction(A_STAFF_NAME, species);

        action.execute(inn);

        verify(inn).hireEmployee(A_STAFF_NAME, species);
    }
}
