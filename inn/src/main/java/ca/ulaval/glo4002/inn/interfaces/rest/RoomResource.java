package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.application.RoomService;
import ca.ulaval.glo4002.inn.domain.rooms.Dormitory;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ReconfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.RoomReconfigurationRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.RoomRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.RoomMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/rooms")
public class RoomResource {

    private final InnService innService;
    private final RoomMapper mapper;
    private final RoomService roomService;

    @Inject
    public RoomResource(InnService innService, RoomService roomService, RoomMapper mapper) {
        this.innService = innService;
        this.roomService = roomService;
        this.mapper = mapper;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response configureRoom(RoomRequest request) {
        ConfigureRoomAction roomConfig = mapper.toAction(request);
        roomService.setUpRoom(roomConfig);
        return Response.accepted().build();
    }

    @PUT
    @Path("/{roomNumber}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response reconfigureRoom(@PathParam("roomNumber") int roomNumber,
                                    RoomReconfigurationRequest request) {
        ReconfigureRoomAction roomReconfig = mapper.toAction(roomNumber, request);
        roomService.reconfigureRoom(roomReconfig);
        return Response.accepted().build();
    }

    @GET
    public Response showRooms() {
        Dormitory dormitory = innService.getRooms();
        return Response.ok(mapper.toResponse(dormitory)).build();
    }

    @GET
    @Path("/rejections")
    public Response showRejectedRooms() {
        RejectedRooms rejectedRooms = innService.getRejectedRooms();
        return Response.ok(mapper.toResponse(rejectedRooms)).build();
    }
}
