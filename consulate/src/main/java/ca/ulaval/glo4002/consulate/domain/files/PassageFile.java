package ca.ulaval.glo4002.consulate.domain.files;

import java.math.BigDecimal;

import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public class PassageFile implements Comparable<PassageFile> {

    private final String existenceNumber;
    private final int visit;
    private HomeDimension dimension;
    private int massKg;
    private final int openedAtHearing;
    private Species species;

    private FileStatus status;
    private Integer boardedAtHearing;
    private BigDecimal feePaid;

    public PassageFile(String existenceNumber, int visit, HomeDimension dimension, int massKg, Species species,
            int openedAtHearing) {
        this(existenceNumber, visit, dimension, massKg, species, openedAtHearing, FileStatus.IN_STAY, null, null);
    }

    public PassageFile(String existenceNumber, int visit, HomeDimension dimension, int massKg, Species species,
            int openedAtHearing, FileStatus status, Integer boardedAtHearing, BigDecimal feePaid) {
        this.existenceNumber = existenceNumber;
        this.visit = visit;
        this.dimension = dimension;
        this.massKg = massKg;
        this.species = species;
        this.openedAtHearing = openedAtHearing;
        this.status = status;
        this.boardedAtHearing = boardedAtHearing;
        this.feePaid = feePaid;
    }

    public void changeStatus(FileStatus status) {
        if (notArchived()) {
            this.status = status;
        }
    }

    public void updateTravellerInformation(
            HomeDimension dimension, int massKg, Species species) {

        if (notArchived()) {
            this.dimension = dimension;
            this.massKg = massKg;
            this.species = species;
        }
    }

    public void markAsBoarded(int hearing, BigDecimal fee) {
        if (notArchived()) {
            this.status = FileStatus.CLOSED;
            this.boardedAtHearing = hearing;
            this.feePaid = fee;
        }
    }

    public String getExistenceNumber() {
        return existenceNumber;
    }

    public int getVisit() {
        return visit;
    }

    public HomeDimension getDimension() {
        return dimension;
    }

    public int getMassKg() {
        return massKg;
    }

    public int getOpenedAtHearing() {
        return openedAtHearing;
    }

    public Integer getBoardedAtHearing() {
        return boardedAtHearing;
    }

    public BigDecimal getFeePaid() {
        return feePaid;
    }

    public FileStatus getStatus() {
        return status;
    }

    private boolean notArchived() {
        return status != FileStatus.CLOSED;
    }

    public Species getSpecies() {
        return species;
    }

    public LaneEntryType getLaneEntryType() {
        return species.getLaneEntryType();
    }

    @Override
    public int compareTo(PassageFile otherFile) {
        return Integer.compare(visit, otherFile.visit);
    }
}
