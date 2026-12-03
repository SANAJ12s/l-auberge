package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.PassageFileResponse;

public class PassageFileMapper {

    public PassageFileResponse toResponse(PassageFile passageFile) {
        return new PassageFileResponse(
                passageFile.getExistenceNumber(),
                passageFile.getVisit(),
                passageFile.getDimension(),
                passageFile.getSpecies().type().name(),
                passageFile.getLaneEntryType(),
                passageFile.getMassKg(),
                passageFile.getStatus(),
                passageFile.getOpenedAtHearing(),
                passageFile.getBoardedAtHearing(),
                PieceMapper.toAmount(passageFile.getFeePaid()));
    }
}
