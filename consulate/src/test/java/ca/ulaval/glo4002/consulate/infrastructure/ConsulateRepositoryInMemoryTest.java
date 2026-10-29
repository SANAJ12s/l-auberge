package ca.ulaval.glo4002.consulate.infrastructure;

import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepositoryTest;

class ConsulateRepositoryInMemoryTest extends ConsulateRepositoryTest {

    private ConsulateRepositoryInMemory repository;

    @Override
    protected ConsulateRepository createConsulateRepository() {
        repository = new ConsulateRepositoryInMemory();
        return repository;
    }

    @Override
    protected ConsulateRepository reopenConsulateRepository() {
        return repository;
    }
}
