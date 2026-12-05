package ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers;

public record PresentTravellerResponse(
        String existenceNumber,
        String travellerName,
        String species,
        int roomNumber,
        Boolean lastMealSatisfied,
        String currentForm,
        String copiedFrom) {
}
