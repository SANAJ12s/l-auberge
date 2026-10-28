package ca.ulaval.glo4002.consulate.domain.dimensions;

public class NoEntryRulesException extends RuntimeException {

    public NoEntryRulesException(HomeDimension dimension) {
        super("dimension " + dimension + " has no entry rules in effect");
    }
}
