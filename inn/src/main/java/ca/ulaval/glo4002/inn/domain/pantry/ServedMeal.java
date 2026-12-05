package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.List;

public record ServedMeal(List<ServedPortion> servedPortions) {

    public ServedMeal {
        servedPortions = List.copyOf(servedPortions);
    }

    public boolean isSatisfied() {
        return servedPortions.stream().allMatch(ServedPortion::isSatisfied);
    }
}
