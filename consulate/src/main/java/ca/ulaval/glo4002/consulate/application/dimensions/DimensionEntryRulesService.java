package ca.ulaval.glo4002.consulate.application.dimensions;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.EntryRules;
import jakarta.inject.Inject;

public class DimensionEntryRulesService {

    private final ConsulateRepository repository;

    @Inject
    public DimensionEntryRulesService(ConsulateRepository repository) {
        this.repository = repository;
    }

    public void submitRules(Dimension dimension, EntryRules rules) {
        Consulate consulate = repository.getConsulate();
        consulate.submitEntryRules(dimension, rules);
        repository.save(consulate);
    }

    public EntryRules getEffectiveRules(Dimension dimension) {
        return repository.getConsulate().getEffectiveEntryRules(dimension);
    }
}
