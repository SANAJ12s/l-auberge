package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import java.math.BigDecimal;

import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.EntryRules;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.EntryRulesRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.EntryRulesResponse;

public class EntryRulesMapper {

    public EntryRules toDomain(EntryRulesRequest request) {
        return new EntryRules(request.getEntryQuota(), BigDecimal.valueOf(request.getCrossingFee()));
    }

    public EntryRulesResponse toResponse(Dimension dimension, EntryRules entryRules) {
        return new EntryRulesResponse(dimension.name(),
                entryRules.getEntryQuota(),
                entryRules.getCrossingFee().floatValue());
    }

}
