package ca.ulaval.glo4002.inn.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.species.StaffSpecies;
import ca.ulaval.glo4002.inn.domain.staff.StaffMembers;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StaffServiceTest {

    @Mock
    private InnRepository repository;
    @Mock
    private Inn inn;
    @Mock
    private StaffSpecies species;
    @InjectMocks
    private StaffService service;
    private HireEmployeeAction aHireAction;

    @BeforeEach
    void setUp() {
        when(repository.getInn()).thenReturn(inn);
        aHireAction = new HireEmployeeAction("Ortie", species);
    }

    @Test
    void whenHire_thenActionIsAddedToTheInn() {
        service.hire(aHireAction);

        verify(inn).addEmployeeAction(aHireAction);
    }

    @Test
    void whenHire_thenInnIsSaved() {
        service.hire(aHireAction);

        verify(repository).save(inn);
    }

    @Test
    void whenGetStaffMembers_thenStaffMembersOfTheInnAreReturned() {
        StaffMembers staffMembers = new StaffMembers();
        when(inn.getStaffMembers()).thenReturn(staffMembers);

        StaffMembers returnedStaffMembers = service.getStaffMembers();

        assertSame(staffMembers, returnedStaffMembers);
    }
}
