package ca.ulaval.glo4002.inn.domain;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;

public record ActionContext(
        int night,
        Pantry pantry) {
}
