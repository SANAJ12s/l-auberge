package ca.ulaval.glo4002.consulate.infrastructure;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;

public class ConsulateRepositoryInMemory implements ConsulateRepository {

    DimensionEntryRules dimensionEntryRules = new DimensionEntryRules();

    private Consulate consulate = new Consulate(dimensionEntryRules);

    public ConsulateRepositoryInMemory() {
    }

    @Override
    public Consulate getConsulate() {
        return consulate;
    }

    @Override
    public void save(Consulate consulate) {
        this.consulate = consulate;
    }
}
