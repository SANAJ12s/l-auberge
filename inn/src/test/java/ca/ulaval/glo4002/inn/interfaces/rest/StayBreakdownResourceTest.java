package ca.ulaval.glo4002.inn.interfaces.rest;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayBreakdown;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.StayBreakdownResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.StayBreakdownMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StayBreakdownResourceTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final boolean SHARED_ROOM = false;
    private static final int AN_APPETITE = 3;
    private static final BigDecimal A_RATE = BigDecimal.valueOf(150);
    private static final StayBreakdown A_STAY_BREAKDOWN = new StayBreakdown(new ExistenceNumber(AN_EXISTENCE_NUMBER),
            SHARED_ROOM, AN_APPETITE, new Piece(A_RATE), List.of(), AN_APPETITE, new Piece(A_RATE), List.of());
    private static final StayBreakdownResponse THE_MAPPED_BREAKDOWN = new StayBreakdownResponse(AN_EXISTENCE_NUMBER,
            SHARED_ROOM, AN_APPETITE, A_RATE, List.of(), AN_APPETITE, A_RATE, List.of());

    @Mock
    private InnService innService;
    @Mock
    private StayBreakdownMapper stayBreakdownMapper;
    @InjectMocks
    private StayBreakdownResource stayBreakdownResource;

    @BeforeEach
    void setUp() {
        when(innService.getStayBreakdown(AN_EXISTENCE_NUMBER)).thenReturn(A_STAY_BREAKDOWN);
        when(stayBreakdownMapper.toResponse(A_STAY_BREAKDOWN)).thenReturn(THE_MAPPED_BREAKDOWN);
    }

    @Test
    void whenGetStayBreakdown_thenRespondsOk() {
        Response response = stayBreakdownResource.getStayBreakdown(AN_EXISTENCE_NUMBER);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    void whenGetStayBreakdown_thenRespondsWithTheMappedBreakdown() {
        Response response = stayBreakdownResource.getStayBreakdown(AN_EXISTENCE_NUMBER);

        assertSame(THE_MAPPED_BREAKDOWN, response.getEntity());
    }
}
