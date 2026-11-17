package ca.ulaval.glo4002.inn.interfaces;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.inn.interfaces.rest.*;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.*;

public class InterfacesBinder extends AbstractBinder {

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
        bindAsContract(TravellerResource.class);
        bindAsContract(SubscriptionResource.class);
        bindAsContract(StaffResource.class);
        bindAsContract(AmenityResource.class);
    }

    private void bindMappers() {
        bindAsContract(OrderMapper.class);
        bindAsContract(PantryMapper.class);
        bindAsContract(RoomMapper.class);
        bindAsContract(StayMapper.class);
        bindAsContract(TravellerMapper.class);
        bindAsContract(SubscriptionMapper.class);
        bindAsContract(LastNightSummaryMapper.class);
        bindAsContract(StaffMapper.class);
        bindAsContract(AmenityMapper.class);
    }
}
