package ca.ulaval.glo4002.inn.domain.staff;

import java.util.List;

public interface Dispatch {

    void assign(List<Employee> available);
}
