package ca.ulaval.glo4002.consulate.domain.files;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.species.Species;

public class PassageFile implements Comparable<PassageFile> {

    private final String existenceNumber;
    private final int visit;
    private HomeDimension dimension;
    private int massKg;
    private final int openedAtHearing;
    private Species species;

    private FileStatus status;
    private Integer boardedAtHearing;
    private Piece feePaid;

    public PassageFile(String existenceNumber, int visit, HomeDimension dimension, int massKg, Species species,
            int openedAtHearing) {
        this(existenceNumber, visit, dimension, massKg, species, openedAtHearing, FileStatus.IN_STAY, null, null);
    }

    public PassageFile(String existenceNumber, int visit, HomeDimension dimension, int massKg, Species species,
            int openedAtHearing, FileStatus status, Integer boardedAtHearing, Piece feePaid) {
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

    public void markReadyToBoard() {
        if (!isClosed()) {
            this.status = FileStatus.TO_BOARD;
        }
    }

    public void updateTravellerInformation(
            HomeDimension dimension, int massKg, Species species) {
        if (!isClosed()) {
            this.dimension = dimension;
            this.massKg = massKg;
            this.species = species;
        }
    }

    public void markAsBoarded(int hearing, Piece fee) {
        if (!isClosed()) {
            this.status = FileStatus.CLOSED;
            this.boardedAtHearing = hearing;
            this.feePaid = fee;
        }
    }

    public PassageFile copy() {
        return new PassageFile(existenceNumber, visit, dimension, massKg, species, openedAtHearing, status,
                boardedAtHearing, feePaid);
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

    public Piece getFeePaid() {
        return feePaid;
    }

    public FileStatus getStatus() {
        return status;
    }

    public boolean isClosed() {
        return status == FileStatus.CLOSED;
    }

    public boolean isReadyToBoard(HomeDimension dimension, LaneEntryType laneEntryType) {
        return status == FileStatus.TO_BOARD && this.dimension == dimension && getLaneEntryType() == laneEntryType;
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
