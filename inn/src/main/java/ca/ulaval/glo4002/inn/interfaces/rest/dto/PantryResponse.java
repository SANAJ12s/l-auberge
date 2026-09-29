package ca.ulaval.glo4002.inn.interfaces.rest.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class PantryResponse {

    public List<PantryItemResponse> reserves;

    @JsonCreator
    public PantryResponse(
            @JsonProperty(value = "reserves", required = true) List<PantryItemResponse> reserves) {
       this.reserves = reserves;
    }
}
