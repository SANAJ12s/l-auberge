package ca.ulaval.glo4002.consulate.interfaces.rest;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.PassageFileMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;

@Path("/files/{existenceNumber}")
public class PassageFilesResource {

    private final ConsulateService consulateService;
    private final PassageFileMapper mapper;

    @Inject
    public PassageFilesResource(PassageFileMapper mapper, ConsulateService consulateService) {
        this.mapper = mapper;
        this.consulateService = consulateService;
    }

    @GET
    @Path("/current")
    public Response consultCurrentPassageFile(@PathParam("existenceNumber") String existenceNumber) {
        PassageFile passageFile = consulateService.getCurrentPassageFile(existenceNumber);
        return Response.ok(mapper.toResponse(passageFile)).build();
    }

    @GET
    @Path("/visits/{visit}")
    public Response consultPassageFile(
            @PathParam("existenceNumber") String existenceNumber,
            @PathParam("visit") int visit) {
        PassageFile passageFile = consulateService.getVisitPassageFile(existenceNumber, visit);
        return Response.ok(mapper.toResponse(passageFile)).build();
    }
}
