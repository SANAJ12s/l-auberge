package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import java.math.BigDecimal;

import ca.ulaval.glo4002.consulate.domain.Piece;

final class PieceMapper {

    private PieceMapper() {
    }

    static BigDecimal toAmount(Piece piece) {
        return piece == null ? null : piece.getAmount();
    }
}
