package ca.ulaval.glo4002.consulate.interfaces;

import ca.ulaval.glo4002.consulate.interfaces.rest.NightLogsResource;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.FactMapper;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.NightLogsMapper;
import org.glassfish.hk2.utilities.binding.AbstractBinder;

public class InterfacesBinder extends AbstractBinder {
    @Override
    protected void configure() {
        bindResources();
        bindMappers();
    }

    private void bindResources() {
        bindAsContract(NightLogsResource.class);
    }

    private void bindMappers() {
        bindAsContract(NightLogsMapper.class);
        bindAsContract(FactMapper.class);
    }
}
