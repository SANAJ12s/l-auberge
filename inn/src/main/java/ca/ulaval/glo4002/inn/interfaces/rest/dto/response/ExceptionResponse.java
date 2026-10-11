package ca.ulaval.glo4002.inn.interfaces.rest.dto.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ExceptionResponse {

    public final String message;

    @JsonCreator
    public ExceptionResponse(@JsonProperty("message") String message) {
        this.message = message;
    }
}
