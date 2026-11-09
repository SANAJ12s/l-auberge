package ca.ulaval.glo4002.inn.domain.staff;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.travellers.Species;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StaffTest {

    private static final String A_NAME = "Ortie";
    private static final Species A_SPECIES = Species.PLANTAGENET;
    private static final Species ANOTHER_SPECIES = Species.MENHIR;
    private static final int ONE_EMPLOYEE = 1;

    @Mock
    private Employee exhaustedEmployee;

    private Staff staff;

    @BeforeEach
    void setUp() {
        staff = new Staff();
    }

    @Test
    void givenANameAlreadyUsed_whenAddEmployee_thenTheSecondHireIsIgnored() {
        staff.addEmployee(A_NAME, A_SPECIES);

        staff.addEmployee(A_NAME, ANOTHER_SPECIES);

        assertEquals(ONE_EMPLOYEE, staff.getAllEmployees().size());
    }

    @Test
    void givenAnExhaustedEmployee_whenGetAvailableEmployees_thenHeIsExcluded() {
        when(exhaustedEmployee.isExhausted()).thenReturn(true);
        staff.getAllEmployees().add(exhaustedEmployee);

        List<Employee> availableEmployees = staff.getAvailableEmployees();

        assertEquals(List.of(), availableEmployees);
    }
}
