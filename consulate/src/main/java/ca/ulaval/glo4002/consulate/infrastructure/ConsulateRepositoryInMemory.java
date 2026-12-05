package ca.ulaval.glo4002.consulate.infrastructure;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;

public class ConsulateRepositoryInMemory implements ConsulateRepository {

    private Consulate consulate = new Consulate();

    public ConsulateRepositoryInMemory() {
    }

    @Override
    public Consulate getConsulate() {
        return consulate.copy();
    }

    @Override
    public void save(Consulate consulate) {
        this.consulate = consulate.copy();
    }
}
