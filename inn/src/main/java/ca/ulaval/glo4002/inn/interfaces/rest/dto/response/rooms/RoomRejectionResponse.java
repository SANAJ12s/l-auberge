package ca.ulaval.glo4002.inn.interfaces.rest.dto.response.rooms;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;

public class RoomRejectionResponse {

    public RoomNumber roomNumber;
    public Operation operation;
    public int rejectedAtNight;
    public Reason reason;

    @JsonCreator
    public RoomRejectionResponse(
            @JsonProperty(value = "roomNumber", required = true) RoomNumber roomNumber,
            @JsonProperty(value = "operation", required = true) Operation operation,
            @JsonProperty(value = "rejectedAtNight", required = true) int rejectedAtNight,
            @JsonProperty(value = "reason", required = true) Reason reason) {
        this.roomNumber = roomNumber;
        this.operation = operation;
        this.rejectedAtNight = rejectedAtNight;
        this.reason = reason;
    }
}
