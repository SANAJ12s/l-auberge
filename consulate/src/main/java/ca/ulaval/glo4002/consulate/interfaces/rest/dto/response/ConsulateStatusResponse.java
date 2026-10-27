package ca.ulaval.glo4002.consulate.interfaces.rest.dto.response;

public record ConsulateStatusResponse(int currentHearing, int lastReceivedNight, int lastReadNight) {
}
