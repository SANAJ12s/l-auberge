package ca.ulaval.glo4002.consulate.infrastructure;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;

public class InfrastructureBinder extends AbstractBinder {

    @Override
    protected void configure() {
        bind(new ConsulateRepositoryInMemory()).to(ConsulateRepository.class);
    }
}
