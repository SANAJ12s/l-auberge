package ca.ulaval.glo4002.inn.domain.travellers.diet;

import java.util.List;

public interface Diet {

    List<PortionWidthdrawal> consume(int portions);
}
