package ca.ulaval.glo4002.consulate.infrastructure;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import jakarta.inject.Singleton;

public class InfrastructureBinder extends AbstractBinder {

    @Override
    protected void configure() {
        bind(ConsulateRepositoryInMemory.class)
                .to(ConsulateRepository.class)
                .in(Singleton.class);
    }
}
