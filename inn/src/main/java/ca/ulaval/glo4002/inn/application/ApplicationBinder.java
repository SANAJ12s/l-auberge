package ca.ulaval.glo4002.inn.application;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

public class ApplicationBinder extends AbstractBinder {

    @Override
    protected void configure() {
        bindAsContract(InnService.class);
        bindAsContract(FoodService.class);
        bindAsContract(RoomService.class);
        bindAsContract(StaffService.class);
        bindAsContract(AmenityService.class);
    }
}
