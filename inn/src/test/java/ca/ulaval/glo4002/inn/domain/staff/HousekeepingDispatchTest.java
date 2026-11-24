package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.HousekeepingDispatch;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HousekeepingDispatchTest {

    private static final String AN_EMPLOYEE_NAME = "A";
    private static final String ANOTHER_EMPLOYEE_NAME = "B";
    private static final SpeciesFactory SPECIES_FACTORY = new SpeciesFactory(new DietFactory());
    private static final NonMetamorphableSpecies PLANTAGENET = SPECIES_FACTORY.createStaffSpecies("PLANTAGENET");
    private static final NonMetamorphableSpecies MENHIR = SPECIES_FACTORY.createStaffSpecies("MENHIR");
    private static final Requirements PLANTAGENET_REQUIREMENTS = new Requirements(Atmosphere.HUMID, Gravity.NORMAL,
            Temperature.HOT);
    private static final Requirements MENHIR_REQUIREMENTS = new Requirements(Atmosphere.STANDARD, Gravity.HEAVY,
            Temperature.COLD);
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
        Employee plantagenet = addAvailable(PLANTAGENET);
        givenOccupiedAmbiances(MENHIR_REQUIREMENTS, PLANTAGENET_REQUIREMENTS);

        housekeepingDispatch.assign(available);

        assertEquals(Post.HOUSEKEEPING, plantagenet.getCurrentPost());
    }

    @Test
    void givenTwoCompatibleEmployees_whenAssign_thenOnlyOneIsPosted() {
        addAvailable(AN_EMPLOYEE_NAME, PLANTAGENET);
        addAvailable(ANOTHER_EMPLOYEE_NAME, PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_REQUIREMENTS);

        housekeepingDispatch.assign(available);

        assertEquals(ONE_EMPLOYEE, available.size());
    }

    @Test
    void givenACompatibleEmployee_whenAssign_thenAmbianceIsCleaned() {
        addAvailable(PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_REQUIREMENTS);

        housekeepingDispatch.assign(available);

        verify(rooms).clean(PLANTAGENET_REQUIREMENTS);
    }

    @Test
    void givenNoCompatibleEmployee_whenAssign_thenNothingIsCleaned() {
        addAvailable(MENHIR);
        givenOccupiedAmbiances(PLANTAGENET_REQUIREMENTS);

        housekeepingDispatch.assign(available);

        verify(rooms, never()).clean(any());
    }

    private Employee addAvailable(NonMetamorphableSpecies species) {
        return addAvailable(species.type().name(), species);
    }

    private Employee addAvailable(String staffName, NonMetamorphableSpecies species) {
        Employee employee = new Employee(staffName, species);
        available.add(employee);
        return employee;
    }

    private void givenOccupiedAmbiances(Requirements... requirements) {
        occupiedRequirements.addAll(List.of(requirements));
    }
}
