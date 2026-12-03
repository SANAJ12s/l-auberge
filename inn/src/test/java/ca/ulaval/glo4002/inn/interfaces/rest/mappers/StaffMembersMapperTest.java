package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.species.StaffSpecies;
import ca.ulaval.glo4002.inn.domain.staff.Post;
import ca.ulaval.glo4002.inn.domain.staff.StaffMembers;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StaffRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.StaffResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StaffMembersMapperTest {

    private static final String A_STAFF_NAME = "Ortie";
    private static final SpeciesType A_SPECIES_TYPE = SpeciesType.PLANTAGENET;
    private static final Post A_POST = Post.KITCHEN;
    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int ONE_CONSECUTIVE_NIGHT = 1;

    @Mock
    private SpeciesFactory speciesFactory;
    @Mock
    private StaffSpecies species;
    @InjectMocks
    private StaffMapper mapper;
    private StaffMembers staffMembers;

    @BeforeEach
    void setUp() {
        staffMembers = new StaffMembers();
        staffMembers.hire(A_STAFF_NAME, species);
    }

    @Test
    void whenToAction_thenActionIsMappedFromRequest() {
        StaffRequest request = new StaffRequest(A_STAFF_NAME, A_SPECIES_TYPE.name());
        when(speciesFactory.createStaffSpecies(A_SPECIES_TYPE.name())).thenReturn(species);

        HireEmployeeAction action = mapper.toAction(request);

        assertEquals(new HireEmployeeAction(A_STAFF_NAME, species), action);
    }

    @Test
    void whenToResponse_thenEmployeeIsMappedToResponse() {
        when(species.type()).thenReturn(A_SPECIES_TYPE);
        staffMembers.getEmployees().getFirst().assignPost(A_POST, A_FOOD_TYPE);
        staffMembers.getEmployees().getFirst().endNight();

        StaffResponse response = mapper.toResponse(staffMembers).getFirst();

        assertEquals(A_STAFF_NAME, response.staffName);
        assertEquals(A_SPECIES_TYPE.name(), response.species);
        assertEquals(ONE_CONSECUTIVE_NIGHT, response.consecutiveNights);
        assertFalse(response.exhausted);
        assertEquals(A_POST.toString(), response.currentPost);
        assertEquals(A_FOOD_TYPE.toString(), response.currentFoodType);
    }

    @Test
    void givenAnEmployeeAtRest_whenToResponse_thenPostAndFoodTypeAreNull() {
        when(species.type()).thenReturn(A_SPECIES_TYPE);

        StaffResponse response = mapper.toResponse(staffMembers).getFirst();

        assertNull(response.currentPost);
        assertNull(response.currentFoodType);
    }
}
