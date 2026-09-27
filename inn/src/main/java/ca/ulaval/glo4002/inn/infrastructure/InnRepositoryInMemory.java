package ca.ulaval.glo4002.inn.infrastructure;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.interfaces.rest.NightResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InnRepositoryInMemory implements InnRepository {
    private Logger logger = LoggerFactory.getLogger(NightResource.class);
    private Inn inn = new Inn();

    public InnRepositoryInMemory() {
        logger.info("In Repository InMemory");
    }

    @Override
    public Inn findInn() {
        return inn;
    }

    @Override
    public void save(Inn inn) {
        this.inn = inn;
    }
}
