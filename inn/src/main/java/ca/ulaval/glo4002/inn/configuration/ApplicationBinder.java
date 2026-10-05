package ca.ulaval.glo4002.inn.configuration;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.infrastructure.InnRepositoryInMemory;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.OrderMapper;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.SubscriptionMapper;
import jakarta.inject.Singleton;

public class ApplicationBinder extends AbstractBinder {

    @Override
    protected void configure() {
        bind(InnRepositoryInMemory.class).to(InnRepository.class).in(Singleton.class);
        bind(InnService.class).to(InnService.class).in(Singleton.class);
        bind(OrderMapper.class).to(OrderMapper.class).in(Singleton.class);
        bind(SubscriptionMapper.class).to(SubscriptionMapper.class).in(Singleton.class);
    }
}
