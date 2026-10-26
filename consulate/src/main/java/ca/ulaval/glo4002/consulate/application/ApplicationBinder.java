package ca.ulaval.glo4002.consulate.application;
import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;

import jakarta.inject.Singleton;
import org.glassfish.hk2.utilities.binding.AbstractBinder;

public class ApplicationBinder extends AbstractBinder {

    @Override
    protected void configure() {
        bindAsContract(ConsulateService.class);

        bindAsContract(DimensionEntryRules.class)
                .in(Singleton.class);

    }
}
