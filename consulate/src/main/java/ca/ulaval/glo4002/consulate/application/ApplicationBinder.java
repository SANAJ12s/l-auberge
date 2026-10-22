package ca.ulaval.glo4002.consulate.application;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

public class ApplicationBinder extends AbstractBinder {

    @Override
    protected void configure() {
        bindAsContract(ConsulateService.class);
    }
}
