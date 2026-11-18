package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.HousekeepingDispatch;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HousekeepingDispatchTest {

    private static final String AN_EMPLOYEE_NAME = "A";
    private static final String ANOTHER_EMPLOYEE_NAME = "B";
    private static final Requirements PLANTAGENET_REQUIREMENTS = Species.PLANTAGENET.getSuitableAmbiance();
    private static final Requirements MENHIR_REQUIREMENTS = Species.MENHIR.getSuitableAmbiance();
    private static final int ONE_EMPLOYEE = 1;

    @Mock
    private Rooms rooms;

    private final List<Requirements> occupiedRequirements = new ArrayList<>();
    private final List<Employee> available = new ArrayList<>();

    private HousekeepingDispatch housekeepingDispatch;

    @BeforeEach
    void setUp() {
        housekeepingDispatch = new HousekeepingDispatch(rooms);
        when(rooms.occupiedAmbiancesByLowestRoomNumber()).thenReturn(occupiedRequirements);
    }

    @Test
    void givenUnstaffableAmbiance_whenAssign_thenNextAmbianceIsStaffed() {
        Employee plantagenet = addAvailable(Species.PLANTAGENET);
        givenOccupiedAmbiances(MENHIR_REQUIREMENTS, PLANTAGENET_REQUIREMENTS);

        housekeepingDispatch.assign(available);

        assertEquals(Post.HOUSEKEEPING, plantagenet.getCurrentPost());
    }

    @Test
    void givenTwoCompatibleEmployees_whenAssign_thenOnlyOneIsPosted() {
        addAvailable(AN_EMPLOYEE_NAME, Species.PLANTAGENET);
        addAvailable(ANOTHER_EMPLOYEE_NAME, Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_REQUIREMENTS);

        housekeepingDispatch.assign(available);

        assertEquals(ONE_EMPLOYEE, available.size());
    }

    @Test
    void givenACompatibleEmployee_whenAssign_thenAmbianceIsCleaned() {
        addAvailable(Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_REQUIREMENTS);

        housekeepingDispatch.assign(available);

        verify(rooms).clean(PLANTAGENET_REQUIREMENTS);
    }

    @Test
    void givenNoCompatibleEmployee_whenAssign_thenNothingIsCleaned() {
        addAvailable(Species.MENHIR);
        givenOccupiedAmbiances(PLANTAGENET_REQUIREMENTS);

        housekeepingDispatch.assign(available);

        verify(rooms, never()).clean(any());
    }

    private Employee addAvailable(Species species) {
        return addAvailable(species.name(), species);
    }

    private Employee addAvailable(String staffName, Species species) {
        Employee employee = new Employee(staffName, species);
        available.add(employee);
        return employee;
    }

    private void givenOccupiedAmbiances(Requirements... requirements) {
        occupiedRequirements.addAll(List.of(requirements));
    }
}
