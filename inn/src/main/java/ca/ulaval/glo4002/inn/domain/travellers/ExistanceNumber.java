package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record ExistanceNumber(String existanceNumber) {

    public boolean isValid() {
        String existanceNumberFormat = "EX-\\d{4}-[A-Z]"; // only Q, P, M ?
        Pattern pattern = Pattern.compile(existanceNumberFormat);
        Matcher matcher = pattern.matcher(existanceNumber);

        return matcher.matches();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ExistanceNumber that = (ExistanceNumber) o;
        return Objects.equals(existanceNumber, that.existanceNumber);
    }
}