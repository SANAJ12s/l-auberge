package ca.ulaval.glo4002.inn.application;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.interfaces.rest.NightResource;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InnService {
    private Logger logger = LoggerFactory.getLogger(NightResource.class);
    private InnRepository repository;

    @Inject
    public InnService(InnRepository repository) {
        logger.info("service constructor");
        this.repository = repository;
    }

    public int executeNight() {
        Inn inn = repository.findInn();
        int currentNight = inn.executeNight();
        repository.save(inn);

        return currentNight;
    }
}
