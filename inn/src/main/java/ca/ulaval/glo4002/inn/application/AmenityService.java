package ca.ulaval.glo4002.inn.application;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.travellers.actions.SubscribeAmenityAction;
import jakarta.inject.Inject;

public class AmenityService {

    private final InnRepository repository;

    @Inject
    public AmenityService(InnRepository repository) {
        this.repository = repository;
    }

    public void subscribeAmenity(SubscribeAmenityAction amenity) {
        Inn inn = repository.getInn();
        inn.addAmenityAction(amenity);
        repository.save(inn);
    }
}
