package ca.ulaval.glo4002.consulate.domain.files;

import java.math.BigDecimal;

import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;

public class PassageFile implements Comparable<PassageFile> {

    private final String existenceNumber;
    private final int visit;
    private Dimension dimension;
    private int massKg; // could change ...
    private final int openedAtHearing;

    private FileStatus status;
    private Integer boardedAtHearing;
    private BigDecimal feePaid;

    public PassageFile(String existenceNumber, int visit, Dimension dimension, int massKg, int openedAtHearing) {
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

    public void payFee(BigDecimal paidFee) {
        if (notArchived()) {
            feePaid = paidFee;
        }
    }

    public void updateTravellerInformation(
            Dimension dimension, int massKg) {
        if (notArchived()) {
            this.dimension = dimension;
            this.massKg = massKg;
        }
    }

    public void markAsBoarded(int hearing, BigDecimal fee) {
        if (status != FileStatus.TO_BOARD) {
            return;
        }
        this.status = FileStatus.CLOSED;
        this.boardedAtHearing = hearing;
        this.feePaid = fee;
    }

    public String getExistenceNumber() {
        return existenceNumber;
    }

    public int getVisit() {
        return visit;
    }

    public Dimension getDimension() {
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

    @Override
    public int compareTo(PassageFile otherFile) {
        return Integer.compare(visit, otherFile.visit);
    }
}
