package ca.ulaval.glo4002.consulate.interfaces;

import ca.ulaval.glo4002.consulate.interfaces.rest.*;
import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.*;

public class InterfacesBinder extends AbstractBinder {

    @Override
    protected void configure() {
        bindResources();
        bindMappers();
    }

    private void bindResources() {
        bindAsContract(NightLogsResource.class);
        bindAsContract(PassageFilesResource.class);
        bindAsContract(HearingResource.class);
        bindAsContract(DimensionEntryRulesResource.class);
        bindAsContract(DimensionsResource.class);
    }

    private void bindMappers() {
        bindAsContract(NightLogsMapper.class);
        bindAsContract(FactMapper.class);
        bindAsContract(PassageFileMapper.class);
        bindAsContract(LaneMapper.class);
        bindAsContract(EntryRulesMapper.class);
        bindAsContract(DimensionMapper.class);
    }
}
