package ca.ulaval.glo4002.inn.interfaces.rest.dto;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class RejectedRoomsResponse {
    public int roomNumber;
    public Operation operation;
    public Reason reason;
    public int rejectedNight;


    @JsonCreator
    public RejectedRoomsResponse(
            @JsonProperty(value = "roomNumber", required = true) int roomNumber,
            @JsonProperty(value = "operation", required = true) String operation,
            @JsonProperty(value = "rejectedNight", required = true) int rejectedNight,
            @JsonProperty(value = "reason", required = true) String reason)
             {
        this.roomNumber = roomNumber;
        this.operation = Operation.valueOf(operation);
        this.rejectedNight = rejectedNight;
        this.reason = Reason.valueOf(reason);
    }
}
