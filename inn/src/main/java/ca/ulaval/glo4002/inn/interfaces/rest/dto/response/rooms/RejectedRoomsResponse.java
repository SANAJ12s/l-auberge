package ca.ulaval.glo4002.inn.interfaces.rest.dto.response.rooms;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RoomRefusal;

public class RejectedRoomsResponse {

    public int roomNumber;
    public Operation operation;
    public RoomRefusal reason;
    public int rejectedAtNight;

    @JsonCreator
    public RejectedRoomsResponse(
            @JsonProperty(value = "roomNumber", required = true) int roomNumber,
            @JsonProperty(value = "operation", required = true) String operation,
            @JsonProperty(value = "rejectedAtNight", required = true) int rejectedAtNight,
            @JsonProperty(value = "reason", required = true) String reason) {
        this.roomNumber = roomNumber;
        this.operation = Operation.valueOf(operation);
        this.rejectedAtNight = rejectedAtNight;
        this.reason = RoomRefusal.valueOf(reason);
    }
}
