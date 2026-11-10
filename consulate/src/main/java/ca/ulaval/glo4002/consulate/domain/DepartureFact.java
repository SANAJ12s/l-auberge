package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.files.PassageFiles;

public final class DepartureFact extends Fact {

    public DepartureFact(String existenceNumber) {
        super(FactType.TRAVELLER_LEFT, existenceNumber);
    }

    @Override
    public void applyTo(PassageFiles passageFiles, int currentHearing) {
        passageFiles.markTravellerAsReadyToBoard(this);
    }
}
