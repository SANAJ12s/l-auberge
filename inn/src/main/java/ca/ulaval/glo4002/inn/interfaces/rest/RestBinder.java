package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.interfaces.rest.mappers.exceptions.TravellerNotFoundExceptionMapper;
import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.inn.interfaces.rest.mappers.*;

public class RestBinder extends AbstractBinder {

    @Override
    protected void configure() {
        bindMappers();
        bindResources();
    }

    private void bindResources() {
        bindAsContract(NightResource.class);
        bindAsContract(InnResource.class);
        bindAsContract(OrderResource.class);
        bindAsContract(PantryResource.class);
        bindAsContract(RoomResource.class);
        bindAsContract(StayResource.class);
    }

    private void bindMappers() {
        bindAsContract(OrderMapper.class);
        bindAsContract(PantryMapper.class);
        bindAsContract(RoomMapper.class);
        bindAsContract(StayMapper.class);
        bindAsContract(TravellerMapper.class);
    }
}
