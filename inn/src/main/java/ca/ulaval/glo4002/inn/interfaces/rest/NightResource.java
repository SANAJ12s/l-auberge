package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.InnService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Path("/nights")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NightResource {
    private Logger logger = LoggerFactory.getLogger(NightResource.class);
    private final InnService innService;

    @Inject
    public NightResource(InnService innService) {
        logger.info("NightResource constructor");
        this.innService = innService;
    }

    @POST
    public NightResponse executeNight() {
        logger.info("test1");
        int currentNight = innService.executeNight();
        logger.info("test2");
        return new NightResponse(currentNight);
    }


}
