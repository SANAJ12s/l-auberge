package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import ca.ulaval.glo4002.consulate.domain.Fact;
import ca.ulaval.glo4002.consulate.domain.Facts;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.NightLogsRequest;

import java.util.List;

public class NightLogsMapper {
    private FactMapper factMapper;

    public NightLogsMapper(FactMapper factMapper) {
        this.factMapper = factMapper;
    }

    public NightLog toDomain(NightLogsRequest request) {
        Facts domainFacts = new Facts();
        request.facts.stream()
                .map(factMapper::toDomain)
                .forEach(domainFacts::addFact);

        return new NightLog(
                request.night,
                domainFacts
        );
    }
}
