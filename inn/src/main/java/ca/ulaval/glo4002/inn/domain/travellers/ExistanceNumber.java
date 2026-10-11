package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record ExistanceNumber(String existanceNumber) {

    public boolean isValid() {
        String existanceNumberFormat = "EX-\\d{4}-[A-Z]"; // only Q, P, M ?
        Pattern pattern = Pattern.compile(existanceNumberFormat);
        Matcher matcher = pattern.matcher(existanceNumber);

        return matcher.matches();
    }
}