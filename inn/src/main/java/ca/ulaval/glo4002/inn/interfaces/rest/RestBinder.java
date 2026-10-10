package ca.ulaval.glo4002.inn.interfaces.rest;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.inn.interfaces.rest.mappers.OrderMapper;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.PantryMapper;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.RoomMapper;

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
    }

    private void bindMappers() {
        bindAsContract(OrderMapper.class);
        bindAsContract(PantryMapper.class);
        bindAsContract(RoomMapper.class);
    }
}
