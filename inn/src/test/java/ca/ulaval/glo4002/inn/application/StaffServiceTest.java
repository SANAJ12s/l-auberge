package ca.ulaval.glo4002.inn.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.staff.Staff;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StaffServiceTest {

    private static final HireEmployeeAction A_HIRE_ACTION = new HireEmployeeAction("Ortie", Species.PLANTAGENET);

    @Mock
    private InnRepository repository;
    @Mock
    private Inn inn;
    @InjectMocks
    private StaffService service;

    @BeforeEach
    void setUp() {
        when(repository.getInn()).thenReturn(inn);
    }

    @Test
    void whenHire_thenActionIsAddedToTheInn() {
        service.hire(A_HIRE_ACTION);

        verify(inn).addEmployeeAction(A_HIRE_ACTION);
    }

    @Test
    void whenHire_thenInnIsSaved() {
        service.hire(A_HIRE_ACTION);

        verify(repository).save(inn);
    }

    @Test
    void whenGetStaff_thenStaffOfTheInnIsReturned() {
        Staff staff = new Staff();
        when(inn.getStaff()).thenReturn(staff);

        Staff returnedStaff = service.getStaff();

        assertSame(staff, returnedStaff);
    }
}
