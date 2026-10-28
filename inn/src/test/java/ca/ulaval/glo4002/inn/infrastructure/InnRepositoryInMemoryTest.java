package ca.ulaval.glo4002.inn.infrastructure;

import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.InnRepositoryTest;

class InnRepositoryInMemoryTest extends InnRepositoryTest {

    @Override
    protected InnRepository createInnRepository() {
        return new InnRepositoryInMemory();
    }
}
