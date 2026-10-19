package ca.ulaval.glo4002.consulate.interfaces.rest;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.NightLogsRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.NightLogsMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/night-logs")
public class NightLogsResource {

    private final ConsulateService consulateService;
    private final NightLogsMapper mapper;

    @Inject
    public NightLogsResource(ConsulateService consulateService, NightLogsMapper mapper) {
        this.consulateService = consulateService;
        this.mapper = mapper;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response postLogs(NightLogsRequest request) {
        NightLog newNightLog = mapper.toDomain(request);
        consulateService.addNightLog(newNightLog);
        return Response.accepted().build();
    }

}
