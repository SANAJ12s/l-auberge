package ca.ulaval.glo4002.inn.infrastructure.consulate.dto;

import java.util.List;

public record NightLogsRequest(int night, List<FactItemRequest> facts) {
}
