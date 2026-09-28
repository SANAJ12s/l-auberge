package ca.ulaval.glo4002.inn.application;

import ca.ulaval.glo4002.inn.application.dto.InnStateDto;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import jakarta.inject.Inject;

public class InnService {

    private InnRepository repository;

    @Inject
    public InnService(InnRepository repository) {
        this.repository = repository;
    }

    public int executeNight() {
        Inn inn = repository.findInn();
        int newNight = inn.executeNight().value();
        repository.save(inn);

        return newNight;
    }

    public InnStateDto getInnState() {
        Inn inn = repository.findInn();
        return new InnStateDto(inn.getCurrentNight().value());
    }
}
