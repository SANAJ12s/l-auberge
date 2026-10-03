package ca.ulaval.glo4002.inn.infrastructure;

import org.jvnet.hk2.annotations.Service;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;

@Service
public class InnRepositoryInMemory implements InnRepository {

    private Inn inn = new Inn();

    public InnRepositoryInMemory() {
    }

    @Override
    public Inn getInn() {
        return inn;
    }

    @Override
    public void save(Inn inn) {
        this.inn = inn;
    }
}
