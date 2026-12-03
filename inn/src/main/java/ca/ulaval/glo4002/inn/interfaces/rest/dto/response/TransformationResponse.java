package ca.ulaval.glo4002.inn.interfaces.rest.dto.response;

public record TransformationResponse(
        String existenceNumber,
        String previousForm,
        String targetForm,
        String copiedFrom,
        int previousRoom,
        int newRoom,
        String outcome) {
}
