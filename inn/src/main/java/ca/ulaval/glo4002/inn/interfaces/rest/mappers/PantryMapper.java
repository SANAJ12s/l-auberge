package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.PantryResponse;

public class PantryMapper {

    public PantryResponse toResponse(Pantry pantry) {
        return new PantryResponse(null);
    }



}
