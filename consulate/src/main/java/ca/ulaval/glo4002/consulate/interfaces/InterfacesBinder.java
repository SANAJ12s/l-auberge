package ca.ulaval.glo4002.consulate.interfaces;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.consulate.interfaces.rest.ConsulateResource;
import ca.ulaval.glo4002.consulate.interfaces.rest.DimensionEntryRulesResource;
import ca.ulaval.glo4002.consulate.interfaces.rest.DimensionsResource;
import ca.ulaval.glo4002.consulate.interfaces.rest.HearingResource;
import ca.ulaval.glo4002.consulate.interfaces.rest.NightLogsResource;
import ca.ulaval.glo4002.consulate.interfaces.rest.PassageFilesResource;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.DimensionMapper;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.EntryRulesMapper;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.FactMapper;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.HearingReportMapper;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.LaneMapper;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.NightLogsMapper;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.PassageFileMapper;

public class InterfacesBinder extends AbstractBinder {

    @Override
    protected void configure() {
        bindResources();
        bindMappers();
    }

    private void bindResources() {
        bindAsContract(ConsulateResource.class);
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
        bindAsContract(HearingReportMapper.class);
    }
}
