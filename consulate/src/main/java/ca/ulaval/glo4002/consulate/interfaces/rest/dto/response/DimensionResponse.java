package ca.ulaval.glo4002.consulate.interfaces.rest.dto.response;

import java.util.List;

public class DimensionResponse {

    public final String dimension;
    public final List<LaneResponse> lanes;

    public DimensionResponse(String dimension, List<LaneResponse> lanes) {
        this.dimension = dimension;
        this.lanes = lanes;
    }
}
