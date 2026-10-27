package ca.ulaval.glo4002.consulate.interfaces.rest.dto.response;

import java.util.List;

public class DimensionResponse {

    public String dimension;
    public List<LaneResponse> lanes;

    public DimensionResponse(String dimension, List<LaneResponse> lanes) {
        this.dimension = dimension;
        this.lanes = lanes;
    }
}
