package ca.ulaval.glo4002.consulate.domain.files;

import ca.ulaval.glo4002.consulate.domain.HomeDimension;

public class PassageFile implements Comparable<PassageFile> {

    private final String existenceNumber;
    private final int visit;
    private final HomeDimension dimension;
    private final int massKg;
    private final int openedAtHearing;

    private FileStatus status;
    private Integer boardedAtHearing;
    private Float feePaid;

    public PassageFile(String existenceNumber, int visit, HomeDimension dimension, int massKg, int openedAtHearing) {
        this.existenceNumber = existenceNumber;
        this.visit = visit;
        this.dimension = dimension;
        this.massKg = massKg;
        this.openedAtHearing = openedAtHearing;
        this.status = FileStatus.IN_STAY;
        this.boardedAtHearing = null;
        this.feePaid = null;
    }

    public void changeStatus(FileStatus status) {
        if (notArchived()) {
            this.status = status;
        }
    }

    public void boardAtHearing(int boardedAtHearing) {
        if (notArchived()) {
            this.boardedAtHearing = boardedAtHearing;
        }
    }

    public void payFee(float paidFee) {
        if (notArchived()) {
            feePaid = paidFee;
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

    public Float getFeePaid() {
        return feePaid;
    }

    public FileStatus getStatus() {
        return status;
    }

    private boolean notArchived() {
        return status != FileStatus.CLOSED;
    }

    @Override
    public int compareTo(PassageFile otherFile) {
        return Integer.compare(visit, otherFile.visit);
    }
}
