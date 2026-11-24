package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.Post;

public interface Assignable {

    Post post();

    void assign(List<Employee> available);
}
