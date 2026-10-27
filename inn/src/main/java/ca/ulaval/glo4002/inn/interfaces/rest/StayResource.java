package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.RoomService;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StayRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.StayMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/stays")
@Consumes(MediaType.APPLICATION_JSON)
public class StayResource {

    private final RoomService roomService;
    private final StayMapper stayMapper;

    @Inject
    public StayResource(RoomService roomService, StayMapper stayMapper) {
        this.roomService = roomService;
        this.stayMapper = stayMapper;
    }

    @POST
    public Response bookStay(StayRequest stayRequest) {
        RequestStayAction requestStayAction = stayMapper.toAction(stayRequest);
        roomService.bookAStay(requestStayAction);
        return Response.accepted().build();
    }
}
