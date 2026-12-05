package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Portion;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayBreakdown;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.BreakdownServingResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.StayBreakdownResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StayBreakdownMapperTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final boolean PRIVATE_ROOM = true;

    private final StayBreakdownMapper mapper = new StayBreakdownMapper();

    @Test
    void whenToResponse_thenResponseCarriesTheBreakdown() {
        StayBreakdown aStayBreakdown = new StayBreakdown(new ExistenceNumber(AN_EXISTENCE_NUMBER), PRIVATE_ROOM, 3,
                new Piece(BigDecimal.valueOf(600)), List.of(AmenityType.SET_MENU, AmenityType.HALF_BOARD), 2,
                new Piece(BigDecimal.valueOf(512)),
                List.of(new Portion(FoodType.PLANT, 1), new Portion(FoodType.MEAT, 1)));

        StayBreakdownResponse response = mapper.toResponse(aStayBreakdown);

        assertEquals(new StayBreakdownResponse(AN_EXISTENCE_NUMBER, PRIVATE_ROOM, 3, new BigDecimal("600.00"),
                List.of("SET_MENU", "HALF_BOARD"), 2, new BigDecimal("512.00"),
                List.of(new BreakdownServingResponse("PLANT", 1), new BreakdownServingResponse("MEAT", 1))),
                response);
    }
}
