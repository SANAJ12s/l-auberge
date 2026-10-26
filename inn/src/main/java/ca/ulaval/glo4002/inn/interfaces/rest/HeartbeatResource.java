package ca.ulaval.glo4002.inn.interfaces.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.HeartbeatResponse;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

@Path("/heartbeat")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class HeartbeatResource {

    private Logger logger = LoggerFactory.getLogger(HeartbeatResource.class);

    @GET
    public HeartbeatResponse heartbeat(@QueryParam("token") @NotNull String token) {
        logger.info("Received heartbeat : " + token);
        return new HeartbeatResponse(token);
    }
}
