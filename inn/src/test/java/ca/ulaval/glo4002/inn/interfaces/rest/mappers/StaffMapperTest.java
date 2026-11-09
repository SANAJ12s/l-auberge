package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.staff.Post;
import ca.ulaval.glo4002.inn.domain.staff.Staff;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StaffRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.StaffResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class StaffMapperTest {

    private static final String A_STAFF_NAME = "Ortie";
    private static final Species A_SPECIES = Species.PLANTAGENET;
    private static final Post A_POST = Post.KITCHEN;
    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int ONE_CONSECUTIVE_NIGHT = 1;

    private final StaffMapper mapper = new StaffMapper();
    private Staff staff;

    @BeforeEach
    void setUp() {
        staff = new Staff();
        staff.addEmployee(A_STAFF_NAME, A_SPECIES);
    }

    @Test
    void whenToAction_thenActionIsMappedFromRequest() {
        StaffRequest request = new StaffRequest(A_STAFF_NAME, A_SPECIES.toString());

        HireEmployeeAction action = mapper.toAction(request);

        assertEquals(new HireEmployeeAction(A_STAFF_NAME, A_SPECIES), action);
    }

    @Test
    void whenToResponse_thenEmployeeIsMappedToResponse() {
        staff.getAllEmployees().getFirst().assignPost(A_POST, A_FOOD_TYPE);
        staff.getAllEmployees().getFirst().endNight();

        StaffResponse response = mapper.toResponse(staff).getFirst();

        assertEquals(A_STAFF_NAME, response.staffName);
        assertEquals(A_SPECIES.toString(), response.species);
        assertEquals(ONE_CONSECUTIVE_NIGHT, response.consecutiveNights);
        assertFalse(response.exhausted);
        assertEquals(A_POST.toString(), response.currentPost);
        assertEquals(A_FOOD_TYPE.toString(), response.currentFoodType);
    }

    @Test
    void givenAnEmployeeAtRest_whenToResponse_thenPostAndFoodTypeAreNull() {
        StaffResponse response = mapper.toResponse(staff).getFirst();

        assertNull(response.currentPost);
        assertNull(response.currentFoodType);
    }
}
