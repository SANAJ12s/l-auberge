package ca.ulaval.glo4002.inn.infrastructure;

import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.InnRepositoryTest;

class InnRepositoryInMemoryTest extends InnRepositoryTest {

    private InnRepositoryInMemory repository;

    @Override
    protected InnRepository createInnRepository() {
        repository = new InnRepositoryInMemory();
        return repository;
    }

    @Override
    protected InnRepository reopenInnRepository() {
        return repository;
    }
}
