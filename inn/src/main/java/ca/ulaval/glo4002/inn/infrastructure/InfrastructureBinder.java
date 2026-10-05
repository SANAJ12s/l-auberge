package ca.ulaval.glo4002.inn.infrastructure;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.inn.domain.InnRepository;
import jakarta.inject.Singleton;

public class InfrastructureBinder extends AbstractBinder {

    @Override
    protected void configure() {
        bind(InnRepositoryInMemory.class).to(InnRepository.class).in(Singleton.class);
    }
}
