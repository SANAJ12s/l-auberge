package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.strategy;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.FeeUnit;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.species.Quidam;
import ca.ulaval.glo4002.consulate.domain.species.Species;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PortalLaneStrategyTest {

    private static final Piece A_CROSSING_FEE = new Piece(new BigDecimal("100.00"));
    private static final Piece A_FEE_PER_UNIT = new Piece(new BigDecimal("5.56"));
    private static final int A_MASS_KG = 120;
    private static final int A_PORTAL_QUOTA = 2;
    private static final Species A_SPECIES = new Quidam();

    private final PortalLaneStrategy strategy = new PortalLaneStrategy();
    private final PassageFile firstFile = createFile("EX-01");
    private final PassageFile secondFile = createFile("EX-02");
    private final PassageFile thirdFile = createFile("EX-03");

    @Test
    void givenMoreFilesThanPortalQuota_whenSelectingBoardedFiles_thenSelectsFirstFilesUpToQuota() {
        List<PassageFile> boardedFiles = strategy.selectBoardedFiles(
                List.of(firstFile, secondFile, thirdFile), new EntryRules(A_PORTAL_QUOTA, A_CROSSING_FEE));

        assertEquals(List.of(firstFile, secondFile), boardedFiles);
    }

    @Test
    void givenPortalBoardedFiles_whenCalculatingQuotaUsed_thenCountsTravellers() {
        assertEquals(2, strategy.calculateQuotaUsed(List.of(firstFile, secondFile)));
    }

    @Test
    void givenPortal_whenCalculatingPayment_thenEachTravellerPaysTheFeePerUnit() {
        assertEquals(A_FEE_PER_UNIT, strategy.calculatePayment(firstFile, A_FEE_PER_UNIT));
    }

    @Test
    void givenPortal_whenGettingFeeUnit_thenIsPerTraveller() {
        assertEquals(FeeUnit.PER_TRAVELLER, strategy.getFeeUnit());
    }

    private PassageFile createFile(String existenceNumber) {
        return new PassageFile(existenceNumber, 1, HomeDimension.SALARIA, A_MASS_KG, A_SPECIES, 1);
    }
}
