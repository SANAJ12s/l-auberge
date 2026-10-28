package ca.ulaval.glo4002.consulate.interfaces.rest;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.hearing.HearingReport;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.hearing.HearingResponse;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.hearing.LastHearingResponse;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.HearingReportMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/hearings")
@Produces(MediaType.APPLICATION_JSON)
public class HearingResource {

    private final ConsulateService consulateService;
    private final HearingReportMapper hearingReportMapper;

    @Inject
    public HearingResource(ConsulateService consulateService, HearingReportMapper hearingReportMapper) {
        this.consulateService = consulateService;
        this.hearingReportMapper = hearingReportMapper;
    }

    @POST
    public Response executeHearing() {
        int hearingNumber = consulateService.executeHearing();
        HearingResponse hearingResponse = new HearingResponse(hearingNumber);
        return Response.ok(hearingResponse).build();
    }

    @GET
    @Path("/last")
    public Response getLastHearingReport() {
        HearingReport report = consulateService.getLastHearingReport();
        LastHearingResponse response = hearingReportMapper.toResponse(report);
        return Response.ok(response).build();
    }
}
