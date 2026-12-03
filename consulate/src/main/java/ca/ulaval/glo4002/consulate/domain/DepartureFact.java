package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.files.PassageFileArchive;

public final class DepartureFact extends Fact {

    public DepartureFact(String existenceNumber) {
        super(FactType.TRAVELLER_LEFT, existenceNumber);
    }

    @Override
    public void applyTo(PassageFileArchive passageFileArchive, int currentHearing) {
        passageFileArchive.markTravellerAsReadyToBoard(this);
    }
}
