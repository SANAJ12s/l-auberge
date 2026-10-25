package ca.ulaval.glo4002.consulate.application;

import org.glassfish.hk2.utilities.binding.AbstractBinder;
import jakarta.inject.Singleton;

import ca.ulaval.glo4002.consulate.application.dimensions.DimensionEntryRulesService;
import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;

public class ApplicationBinder extends AbstractBinder {

    @Override
    protected void configure() {
        bind(ConsulateService.class)
                .to(ConsulateService.class)
                .in(Singleton.class);
        bind(new DimensionEntryRulesService(new DimensionEntryRules())).to(DimensionEntryRulesService.class);
    }
}
