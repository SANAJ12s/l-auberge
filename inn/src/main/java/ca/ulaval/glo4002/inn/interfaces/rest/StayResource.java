package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.travellers.actions.DemandStayAction;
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

    private final InnService innService;
    private final StayMapper stayMapper;

    @Inject
    public StayResource(InnService innService, StayMapper stayMapper) {
        this.innService = innService;
        this.stayMapper = stayMapper;
    }

    @POST
    public Response bookStay(StayRequest stayRequest) {
        DemandStayAction demandStayAction = stayMapper.toAction(stayRequest);
        innService.configureStay(demandStayAction);

        return Response.accepted().build();
    }
}
