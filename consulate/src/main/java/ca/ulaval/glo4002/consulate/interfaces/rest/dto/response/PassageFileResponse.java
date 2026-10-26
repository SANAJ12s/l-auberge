package ca.ulaval.glo4002.consulate.interfaces.rest.dto.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.files.FileStatus;

public class PassageFileResponse {

    public String existenceNumber;
    public int visit;
    public HomeDimension dimension;
    public int massKg;
    public FileStatus status;
    public int openedAtHearing;
    public Integer boardedAtHearing; // peut être null
    public Float feePaid; // peut être null

    @JsonCreator
    public PassageFileResponse(
            @JsonProperty(value = "existenceNumber", required = true) String existenceNumber,
            @JsonProperty(value = "visit", required = true) int visit,
            @JsonProperty(value = "dimension", required = true) HomeDimension dimension,
            @JsonProperty(value = "massKg", required = true) int massKg,
            @JsonProperty(value = "status", required = true) FileStatus status,
            @JsonProperty(value = "openedAtHearing", required = true) int openedAtHearing,
            @JsonProperty(value = "boardedAtHearing", required = true) Integer boardedAtHearing,
            @JsonProperty(value = "feePaid", required = true) Float feePaid) {
        this.existenceNumber = existenceNumber;
        this.visit = visit;
        this.dimension = dimension;
        this.massKg = massKg;
        this.status = status;
        this.openedAtHearing = openedAtHearing;
        this.boardedAtHearing = boardedAtHearing;
        this.feePaid = feePaid;
    }
}
