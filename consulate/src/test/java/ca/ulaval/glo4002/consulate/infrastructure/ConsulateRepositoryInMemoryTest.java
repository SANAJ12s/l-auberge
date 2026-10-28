package ca.ulaval.glo4002.consulate.infrastructure;

import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepositoryTest;

class ConsulateRepositoryInMemoryTest extends ConsulateRepositoryTest {

    @Override
    protected ConsulateRepository createConsulateRepository() {
        return new ConsulateRepositoryInMemory();
    }
}
