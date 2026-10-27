package ca.ulaval.glo4002.inn.infrastructure.consulate.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record FactItemRequest(String type, String existenceNumber, String dimension, Integer massKg, String species) {
}
