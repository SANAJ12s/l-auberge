package ca.ulaval.glo4002.inn.interfaces.rest;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.inn.interfaces.rest.mappers.OrderMapper;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.PantryMapper;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.SubscriptionMapper;

public class RestBinder extends AbstractBinder {

    @Override
    protected void configure() {
        bindAsContract(NightResource.class);
        bindAsContract(InnResource.class);
        bindAsContract(OrderResource.class);
        bindAsContract(OrderMapper.class);
        bindAsContract(PantryResource.class);
        bindAsContract(PantryMapper.class);
        bindAsContract(SubscriptionResource.class);
        bindAsContract(SubscriptionMapper.class);
    }
}
