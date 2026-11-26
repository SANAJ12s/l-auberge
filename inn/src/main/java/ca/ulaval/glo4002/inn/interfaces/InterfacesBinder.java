package ca.ulaval.glo4002.inn.interfaces;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyFactory;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityFactory;
import ca.ulaval.glo4002.inn.interfaces.rest.*;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.*;

public class InterfacesBinder extends AbstractBinder {

    @Override
    protected void configure() {
        bindFactories();
        bindMappers();
        bindResources();
    }

    private void bindFactories() {
        DietFactory dietFactory = new DietFactory();
        bind(new SpeciesFactory(dietFactory)).to(SpeciesFactory.class);
        bind(new AmenityFactory(dietFactory)).to(AmenityFactory.class);
        bind(new StaffingPolicyFactory()).to(StaffingPolicyFactory.class);
    }

    private void bindResources() {
        bindAsContract(NightResource.class);
        bindAsContract(InnResource.class);
        bindAsContract(OrderResource.class);
        bindAsContract(PantryResource.class);
        bindAsContract(RoomResource.class);
        bindAsContract(StayResource.class);
        bindAsContract(StayAmenityResource.class);
        bindAsContract(StayBreakdownResource.class);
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
        bindAsContract(StayBreakdownMapper.class);
        bindAsContract(AmenityMapper.class);
        bindAsContract(TravellerMapper.class);
        bindAsContract(SubscriptionMapper.class);
        bindAsContract(LastNightSummaryMapper.class);
        bindAsContract(StaffMapper.class);
    }
}
