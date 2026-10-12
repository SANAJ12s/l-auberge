package ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class PantryResponse {

    public List<PantryItemResponse> reserves;

    @JsonCreator
    public PantryResponse(
            @JsonProperty(value = "reserves", required = true) List<PantryItemResponse> reserves) {
        this.reserves = reserves;
    }
}
