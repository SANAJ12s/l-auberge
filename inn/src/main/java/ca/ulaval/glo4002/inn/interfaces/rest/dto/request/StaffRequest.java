package ca.ulaval.glo4002.inn.interfaces.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public class StaffRequest {

    public String staffName;
    public String species;

    public StaffRequest(
            @JsonProperty(value = "staffName", required = true) String staffName,
            @JsonProperty(value = "species", required = true) String species) {
        this.staffName = staffName;
        this.species = species;
    }
}
