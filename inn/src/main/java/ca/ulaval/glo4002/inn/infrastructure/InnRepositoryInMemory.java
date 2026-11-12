package ca.ulaval.glo4002.inn.infrastructure;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;

public class InnRepositoryInMemory implements InnRepository {

    private Inn inn = new Inn();

    public InnRepositoryInMemory() {
    }

    @Override
    public Inn getInn() {
        return inn; // TODO: changer ref
    }

    @Override
    public void save(Inn inn) {
        this.inn = inn;
    }
}
