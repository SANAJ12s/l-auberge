package ca.ulaval.glo4002.inn.infrastructure.consulate;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.nightLog.NightLog;
import ca.ulaval.glo4002.inn.infrastructure.consulate.dto.FactItemRequest;
import ca.ulaval.glo4002.inn.infrastructure.consulate.dto.NightLogsRequest;

public class NightLogsMapper {

    private final FactMapper factMapper;

    public NightLogsMapper(FactMapper factMapper) {
        this.factMapper = factMapper;
    }

    public NightLogsRequest toRequest(NightLog nightLog) {
        List<FactItemRequest> factRequests = nightLog.facts()
                .getAllFacts()
                .stream()
                .map(factMapper::toRequest)
                .toList();

        return new NightLogsRequest(
                nightLog.night(),
                factRequests);
    }
}
