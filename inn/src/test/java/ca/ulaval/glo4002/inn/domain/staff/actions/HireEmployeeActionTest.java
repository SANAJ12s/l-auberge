package ca.ulaval.glo4002.inn.domain.staff.actions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class HireEmployeeActionTest {

    private static final String A_STAFF_NAME = "Ortie";
    private static final Species A_SPECIES = Species.PLANTAGENET;

    @Mock
    private Inn inn;

    @Test
    void whenExecute_thenInnHiresTheEmployee() {
        HireEmployeeAction action = new HireEmployeeAction(A_STAFF_NAME, A_SPECIES);

        action.execute(inn);

        verify(inn).hireEmployee(A_STAFF_NAME, A_SPECIES);
    }
}
