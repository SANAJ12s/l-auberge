package ca.ulaval.glo4002.consulate.interfaces.rest.dto.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ExceptionResponse {

    public final String error;
    public final String description;

    @JsonCreator
    public ExceptionResponse(@JsonProperty("error") String error, @JsonProperty("description") String description) {
        this.error = error;
        this.description = description;
    }
}
